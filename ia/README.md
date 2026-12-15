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

## Entorno virtual (`.venv`)

**Entrar (activar):**

```bash
# Windows (PowerShell)
.venv\Scripts\Activate.ps1

# Windows (Git Bash)
source .venv/Scripts/activate

# macOS / Linux
source .venv/bin/activate
```

Al activarlo verás `(financeai-ia)` o `(.venv)` al inicio de la terminal.

> En PowerShell, si aparece un error de ejecución de scripts, ejecuta una vez:
> `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned`

**Salir (desactivar):**

```bash
deactivate
```

## IA con OpenRouter

`POST /resumen-analisis-ia` calcula el perfil con reglas y usa un modelo de
[OpenRouter](https://openrouter.ai) para categorizar los gastos y redactar las recomendaciones
(`src/services/ia.py`). Configúralo en `.env`:

| Variable             | Para qué                                                 | Por defecto                |
| -------------------- | -------------------------------------------------------- | -------------------------- |
| `OPENROUTER_API_KEY` | API key ([crear aquí](https://openrouter.ai/keys))       | sk-or-v.........           |
| `OPENROUTER_MODEL`   | ID del modelo; los terminados en `:free` no tienen costo | `meta/muse-ember-1.1:free` |
| `OPENROUTER_TIMEOUT` | segundos máximos de espera                               | `20`                       |

Sin API key, o si la IA falla o tarda, el endpoint igual responde 200 con una respuesta de respaldo:
perfil e indicadores exactos, gastos en "Otros" y una recomendación genérica.
Ver ejemplos en [docs/ejemplos-perfiles.md](docs/ejemplos-perfiles.md).

> Las descripciones de las transacciones se envían a OpenRouter y al proveedor del modelo.
> Los modelos `:free` pueden registrar los prompts: no envíes datos personales.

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
