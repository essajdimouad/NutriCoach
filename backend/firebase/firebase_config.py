import os
from pathlib import Path
from typing import Any

import firebase_admin
from dotenv import load_dotenv
from fastapi import Header, HTTPException, status
from firebase_admin import auth, credentials, firestore


load_dotenv()


def _get_service_account_path() -> Path:
    service_account_path = os.getenv("FIREBASE_SERVICE_ACCOUNT_PATH")
    if not service_account_path:
        raise RuntimeError("FIREBASE_SERVICE_ACCOUNT_PATH is not configured")

    path = Path(service_account_path)
    if not path.is_absolute():
        path = Path.cwd() / path

    return path


def _initialize_firebase_app() -> firebase_admin.App:
    if firebase_admin._apps:
        return firebase_admin.get_app()

    cred = credentials.Certificate(str(_get_service_account_path()))
    return firebase_admin.initialize_app(cred)


def get_firestore_db() -> Any:
    _initialize_firebase_app()
    return firestore.client()


def verify_firebase_token(id_token: str) -> dict[str, Any]:
    _initialize_firebase_app()
    return auth.verify_id_token(id_token)


def get_current_user_uid(
    authorization: str | None = Header(default=None, alias="Authorization"),
) -> str:
    if not authorization:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Authorization header is required",
        )

    scheme, _, token = authorization.partition(" ")
    if scheme.lower() != "bearer" or not token:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Authorization header must be in the format: Bearer <token>",
        )

    try:
        decoded_token = verify_firebase_token(token)
    except Exception as exc:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid Firebase ID token",
        ) from exc

    uid = decoded_token.get("uid")
    if not uid:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid Firebase ID token",
        )

    return uid
