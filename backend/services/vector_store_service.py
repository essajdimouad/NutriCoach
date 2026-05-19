import logging
from pathlib import Path
from typing import Any

import chromadb
import httpx


logger = logging.getLogger(__name__)

OLLAMA_EMBEDDING_URL = "http://localhost:11434/api/embeddings"
OLLAMA_EMBEDDING_MODEL = "nomic-embed-text"
COLLECTION_NAME = "nutricoach_knowledge"
PROJECT_ROOT = Path(__file__).resolve().parents[1]
KNOWLEDGE_BASE_DIR = PROJECT_ROOT / "knowledge_base"
VECTOR_DB_DIR = PROJECT_ROOT / "vector_db"


def _get_chroma_client():
    VECTOR_DB_DIR.mkdir(exist_ok=True)
    return chromadb.PersistentClient(path=str(VECTOR_DB_DIR))


def _get_collection():
    client = _get_chroma_client()
    return client.get_or_create_collection(name=COLLECTION_NAME)


def load_knowledge_documents() -> list[dict[str, str]]:
    documents = []
    paths = sorted(KNOWLEDGE_BASE_DIR.glob("*.txt"))
    logger.info("Knowledge base files found: %s", len(paths))

    if not paths:
        raise RuntimeError(f"No knowledge base .txt files found in {KNOWLEDGE_BASE_DIR}")

    for path in sorted(KNOWLEDGE_BASE_DIR.glob("*.txt")):
        text = path.read_text(encoding="utf-8").strip()
        if not text:
            continue
        documents.append(
            {
                "source": path.name,
                "text": text,
            }
        )

    if not documents:
        raise RuntimeError("Knowledge base files are empty")

    return documents


def split_text(text: str, chunk_size: int = 700, overlap: int = 120) -> list[str]:
    clean_text = " ".join(text.split())
    if not clean_text:
        return []
    if len(clean_text) <= chunk_size:
        return [clean_text]

    chunks = []
    start = 0
    text_length = len(clean_text)

    while start < text_length:
        end = min(start + chunk_size, text_length)
        chunk = clean_text[start:end].strip()
        if chunk:
            chunks.append(chunk)
        if end == text_length:
            break
        start = max(end - overlap, start + 1)

    return chunks


async def get_ollama_embedding(text: str) -> list[float]:
    async with httpx.AsyncClient(timeout=60.0) as client:
        response = await client.post(
            OLLAMA_EMBEDDING_URL,
            json={
                "model": OLLAMA_EMBEDDING_MODEL,
                "prompt": text,
            },
        )
        response.raise_for_status()
        payload = response.json()

    embedding = payload.get("embedding")
    if not isinstance(embedding, list):
        raise ValueError("Ollama embedding response is missing embedding")
    return [float(value) for value in embedding]


async def build_or_update_index() -> dict[str, int]:
    client = _get_chroma_client()
    try:
        client.delete_collection(name=COLLECTION_NAME)
    except Exception:
        pass

    collection = client.get_or_create_collection(name=COLLECTION_NAME)
    documents = load_knowledge_documents()
    chunk_count = 0
    file_count = 0

    for document in documents:
        chunks = split_text(document["text"])
        if not chunks:
            continue

        file_count += 1
        for chunk_index, chunk_text in enumerate(chunks):
            embedding = await get_ollama_embedding(chunk_text)
            chunk_id = f"{document['source']}::{chunk_index}"
            collection.add(
                ids=[chunk_id],
                documents=[chunk_text],
                metadatas=[{"source": document["source"]}],
                embeddings=[embedding],
            )
            chunk_count += 1

    if file_count == 0:
        raise RuntimeError("No non-empty knowledge base files were indexed")
    if chunk_count == 0:
        raise RuntimeError("No knowledge base chunks were indexed")

    return {
        "chunks_indexed": chunk_count,
        "files_indexed": file_count,
    }


def _collection_count() -> int:
    try:
        return _get_collection().count()
    except Exception:
        return 0


async def ensure_index_exists() -> int:
    count = _collection_count()
    if count > 0:
        return count
    result = await build_or_update_index()
    return result["chunks_indexed"]


async def search_similar_chunks(question: str, top_k: int = 3) -> list[dict[str, Any]]:
    await ensure_index_exists()
    collection = _get_collection()
    if collection.count() == 0:
        return []

    question_embedding = await get_ollama_embedding(question)
    results = collection.query(
        query_embeddings=[question_embedding],
        n_results=top_k,
        include=["documents", "metadatas", "distances"],
    )

    documents = results.get("documents", [[]])[0]
    metadatas = results.get("metadatas", [[]])[0]
    distances = results.get("distances", [[]])[0]
    chunks = []

    for index, document_text in enumerate(documents):
        metadata = metadatas[index] if index < len(metadatas) else {}
        distance = distances[index] if index < len(distances) else None
        chunks.append(
            {
                "text": document_text,
                "source": metadata.get("source", "knowledge_base"),
                "distance": distance,
            }
        )

    return chunks
