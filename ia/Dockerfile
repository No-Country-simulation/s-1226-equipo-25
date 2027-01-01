# stage builder
FROM python:3.11-slim AS builder

COPY --from=ghcr.io/astral-sh/uv:latest /uv /usr/local/bin/uv

# variables de entorno para compilar bytecode y evitar descargas de Python
ENV UV_COMPILE_BYTECODE=1 \
    UV_LINK_MODE=copy \
    UV_PYTHON_DOWNLOADS=never

WORKDIR /app

COPY pyproject.toml uv.lock ./
RUN uv sync --frozen --no-dev --no-install-project

# stage production
FROM python:3.11-slim AS prod

ENV PYTHONUNBUFFERED=1 \
    PATH="/app/.venv/bin:$PATH" \
    MODELO_CLASIFICADOR_PATH=/app/data/modelo_clasificador_gastos_v2.joblib

WORKDIR /app

RUN useradd --system --no-create-home app \
    && mkdir -p /app/data \
    && chown app:app /app/data

COPY --from=builder /app/.venv ./.venv
COPY src ./src

USER app

EXPOSE 8000

CMD ["uvicorn", "src.main:app", "--host", "0.0.0.0", "--port", "8000"]
