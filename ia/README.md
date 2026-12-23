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

## Probar el modelo clasificador de gastos

`POST /clasificar-transacciones-ia` usa el modelo `modelo_clasificador_gastos_v2.joblib`
(TF-IDF de caracteres + regresión logística): clasifica cada transacción por su **descripción**.

> **El modelo se descarga de la nube al arrancar.** Define `MODEL_ORACLE_URL` en `.env` (enlace
> de Oracle Object Storage al `.joblib`); se guarda en `data/raw/` (o en `MODELO_CLASIFICADOR_PATH`)
> y se carga en memoria. Si la descarga falla se usa la copia local; si tampoco existe, la API
> arranca igual pero `/clasificar-transacciones-ia` responde `503`.

El modelo se guardó con el preprocesador `normalizacion_v2.normalizar_descripcion`. Su código está
en `data/raw/normalizacion_v2.py` y se replica en `src/services/normalizacion.py`; la app lo
registra como módulo `normalizacion_v2` al cargar el modelo, no hace falta instalarlo.

```bash
uv run uvicorn src.main:app --port 8000   # el modelo tarda unos segundos en cargar
```

Prueba desde Swagger en <http://localhost:8000/docs> o con curl:

```bash
curl -X POST http://localhost:8000/clasificar-transacciones-ia \
  -H "Content-Type: application/json" \
  -d '{
    "transacciones": [
      {"descripcion": "Uber viaje", "valor": 5000},
      {"descripcion": "Farmacia Farmacity"}
    ]
  }'
```

**Request:**

| Campo         | Tipo   | Detalle                                                          |
| ------------- | ------ | ---------------------------------------------------------------- |
| `descripcion` | texto  | Obligatorio, no vacío. Es lo único que usa el modelo.            |
| `valor`       | número | Opcional. Se acepta pero el modelo v2 no lo utiliza.             |

**Response** (una entrada por transacción, en el mismo orden):

```json
{
  "transacciones": [
    { "descripcion": "Uber viaje", "valor": 5000, "categoria": "Transporte",
      "confianza": 0.91, "nivel_confianza": "ALTA" },
    { "descripcion": "Farmacia Farmacity", "valor": null, "categoria": "Salud",
      "confianza": 0.62, "nivel_confianza": "MEDIA" }
  ]
}
```

`descripcion` y `valor` se devuelven tal como se enviaron (`valor` es `null` si no se envió);
`categoria` es la de mayor probabilidad (14 categorías posibles) y `confianza` es esa
probabilidad (0 a 1). `nivel_confianza` la clasifica así:

| Nivel   | Probabilidad  |
| ------- | ------------- |
| `BAJA`  | < 0.50        |
| `MEDIA` | 0.50 a 0.74   |
| `ALTA`  | >= 0.75       |

Errores: `422` si falta `descripcion` o es inválida, `503` si el modelo no está cargado.

Limitaciones: se entrenó con datos originales y sintéticos, y no está validado para producción.
Descripciones que no se parecen a las de entrenamiento pueden clasificarse con baja confianza.
