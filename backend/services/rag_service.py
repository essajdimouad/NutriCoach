import re
from pathlib import Path
from typing import Any

import httpx

from services.vector_store_service import search_similar_chunks


OLLAMA_URL = "http://localhost:11434/api/generate"
OLLAMA_MODEL = "llama3.2:3b"
KNOWLEDGE_BASE_DIR = Path(__file__).resolve().parent.parent / "knowledge_base"
MEDICAL_KEYWORDS = {
    "diagnostic",
    "diagnostiquer",
    "maladie",
    "symptome",
    "symptomes",
    "symptômes",
    "douleur",
    "traitement",
    "medicament",
    "médicament",
    "diabete",
    "diabète",
    "hypertension",
    "allergie",
    "enceinte",
    "grossesse",
    "trouble alimentaire",
}


def _normalize(text: str) -> str:
    return text.lower()


def _tokenize(text: str) -> set[str]:
    return {
        token
        for token in re.findall(r"[a-zA-ZÀ-ÿ0-9']+", _normalize(text))
        if len(token) > 2
    }


def _load_documents() -> list[dict[str, str]]:
    documents = []
    for path in sorted(KNOWLEDGE_BASE_DIR.glob("*.txt")):
        documents.append(
            {
                "source": path.name,
                "text": path.read_text(encoding="utf-8"),
            }
        )
    return documents


def _split_into_chunks(text: str, source: str, max_words: int = 120) -> list[dict[str, str]]:
    paragraphs = [paragraph.strip() for paragraph in text.split("\n\n") if paragraph.strip()]
    chunks = []

    for paragraph in paragraphs:
        words = paragraph.split()
        if len(words) <= max_words:
            chunks.append({"source": source, "text": paragraph})
            continue

        for start in range(0, len(words), max_words):
            chunk_text = " ".join(words[start:start + max_words]).strip()
            if chunk_text:
                chunks.append({"source": source, "text": chunk_text})

    return chunks


def _load_chunks() -> list[dict[str, str]]:
    chunks = []
    for document in _load_documents():
        chunks.extend(_split_into_chunks(document["text"], document["source"]))
    return chunks


def _find_relevant_chunks(question: str, limit: int = 3) -> list[dict[str, Any]]:
    question_tokens = _tokenize(question)
    scored_chunks = []

    for chunk in _load_chunks():
        chunk_tokens = _tokenize(chunk["text"])
        score = len(question_tokens & chunk_tokens)
        if score > 0:
            scored_chunks.append({**chunk, "score": score})

    if not scored_chunks:
        return [
            {**chunk, "score": 0}
            for chunk in _load_chunks()[:limit]
        ]

    scored_chunks.sort(key=lambda item: item["score"], reverse=True)
    return scored_chunks[:limit]


def _is_medical_question(question: str) -> bool:
    normalized_question = _normalize(question)
    return any(keyword in normalized_question for keyword in MEDICAL_KEYWORDS)


def _build_prompt(question: str, chunks: list[dict[str, Any]]) -> str:
    context = "\n\n".join(
        f"Source: {chunk['source']}\n{chunk['text']}"
        for chunk in chunks
    )
    return f"""System:
Tu es Assistant NutriCoach, un assistant nutritionnel. Réponds en français, simplement et clairement. Tu donnes des conseils généraux, pas un diagnostic médical.

Context:
{context}

Question:
{question}

Answer:"""


def _fallback_answer(question: str, chunks: list[dict[str, Any]]) -> str:
    if _is_medical_question(question):
        return (
            "Je peux donner des conseils généraux, mais pour un problème médical "
            "il faut consulter un professionnel de santé."
        )

    context_summary = " ".join(chunk["text"] for chunk in chunks)
    return (
        "Je n'arrive pas à joindre Ollama ou la base vectorielle pour le moment. "
        f"Voici une réponse basée sur la base locale NutriCoach: {context_summary}"
    )


async def _retrieve_chunks(question: str) -> list[dict[str, Any]]:
    try:
        chunks = await search_similar_chunks(question, top_k=3)
    except Exception:
        chunks = _find_relevant_chunks(question)

    if not chunks:
        chunks = _find_relevant_chunks(question)

    return chunks


async def answer_chat_question(question: str) -> dict:
    chunks = await _retrieve_chunks(question)
    sources = sorted({chunk["source"] for chunk in chunks})

    if _is_medical_question(question):
        return {
            "answer": (
                "Je peux donner des conseils généraux, mais pour un problème médical "
                "il faut consulter un professionnel de santé."
            ),
            "sources": sources,
        }

    prompt = _build_prompt(question, chunks)

    try:
        async with httpx.AsyncClient(timeout=60.0) as client:
            response = await client.post(
                OLLAMA_URL,
                json={
                    "model": OLLAMA_MODEL,
                    "prompt": prompt,
                    "stream": False,
                },
            )
            response.raise_for_status()
            payload = response.json()
    except (httpx.HTTPError, ValueError):
        return {
            "answer": _fallback_answer(question, chunks),
            "sources": sources,
        }

    answer = str(payload.get("response", "")).strip()
    if not answer:
        answer = _fallback_answer(question, chunks)

    return {
        "answer": answer,
        "sources": sources,
    }
