# FinanceAI - IA

Servicio de IA en Python + FastAPI.

## Requisitos

- Python 3.11
- [uv](https://docs.astral.sh/uv/)

## Setup

```bash
cd ia
uv sync
cp .env.example .env
```

## Ejecutar

```bash
uv run fastapi dev src/main.py
```

API en http://localhost:8000 · docs en http://localhost:8000/docs · health en `/health`.

## Tests y lint

```bash
uv run pytest
uv run ruff check .
uv run ruff format .
```
