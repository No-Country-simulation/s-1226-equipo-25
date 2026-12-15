"""Cliente de OpenRouter: clasifica transacciones y redacta recomendaciones.

El perfil, los puntos y los indicadores NO los decide la IA: se calculan por reglas en
`src/services/analisis.py` y se le envían ya resueltos. La IA solo:
    - asigna una categoría (nombre libre) a cada transacción, en el mismo orden;
    - escribe recomendaciones según los factores con menos puntos.

Si algo falla (sin API key, timeout, error HTTP, respuesta inválida) devuelve `None` y el
análisis usa la respuesta de respaldo.
"""

import json
import logging

import httpx
from pydantic import BaseModel, Field, ValidationError, field_validator

from src.config import Settings, get_settings
from src.schemas.analisis import AnalisisRequest, Indicadores, PerfilFinanciero, Puntos

logger = logging.getLogger(__name__)

MAX_LARGO_CATEGORIA = 30

SYSTEM_PROMPT = """Eres un asesor financiero personal. Respondes SIEMPRE en español, tuteando.

REGLAS OBLIGATORIAS (tienen prioridad sobre todo lo demás):
1. PROHIBIDO escribir el símbolo "$" o cualquier símbolo o código de moneda (€, USD, S/, etc.).
   Los montos van solo como números.
   Incorrecto: "tu arriendo de $700". Correcto: "tu arriendo de 700".
2. PROHIBIDO mencionar gastos de educación (cursos, colegio, universidad, libros) o de salud
   (médico, farmacia, seguro, clínica) como algo a recortar, reducir, pausar, revisar, evaluar
   o cancelar. Son inversiones: el ahorro se busca en otras categorías.
   Incorrecto: "Revisa tu curso de inglés (125)". Correcto: no proponer nada sobre el curso.

Recibirás un JSON con los datos financieros de un usuario: ingreso mensual, indicadores,
el desglose de puntos por factor (cada factor vale 0, 1 o 2; más es mejor), el perfil ya
decidido y la lista de transacciones (gastos) con su índice.

Tu tarea:
1. Asigna a CADA transacción una categoría corta en español (1 a 3 palabras, por ejemplo
   "Vivienda", "Alimentación", "Transporte", "Salud", "Mascotas", "Regalos"). Usa el mismo
   nombre para gastos del mismo tipo. Devuelve una categoría por transacción, en el mismo orden.
2. Escribe entre 2 y 5 recomendaciones concretas y accionables (máx. 200 caracteres cada una).
   Prioriza los factores con menos puntos y menciona montos o categorías reales del usuario.
   No cambies ni discutas el perfil: ya está decidido.

Antes de responder, revisa cada recomendación: si contiene "$" o propone recortar
educación o salud, reescríbela.

Responde SOLO con un objeto JSON, sin texto adicional, con esta forma exacta:
{"categorias": ["...", "..."], "recomendaciones": ["...", "..."]}"""


class ResultadoIA(BaseModel):
    categorias: list[str]
    recomendaciones: list[str] = Field(min_length=1, max_length=5)

    @field_validator("categorias")
    @classmethod
    def normalizar_categorias(cls, valores: list[str]) -> list[str]:
        # "salud", "SALUD " y "Salud" se agrupan como "Salud".
        normalizadas = []
        for valor in valores:
            texto = " ".join(valor.split())
            if not texto:
                raise ValueError("categoría vacía")
            normalizadas.append(texto[:MAX_LARGO_CATEGORIA].capitalize())
        return normalizadas

    @field_validator("recomendaciones")
    @classmethod
    def limpiar_recomendaciones(cls, valores: list[str]) -> list[str]:
        limpias = [v.strip() for v in valores if v.strip()]
        if not limpias:
            raise ValueError("sin recomendaciones")
        return limpias


def _mensaje_usuario(
    data: AnalisisRequest,
    indicadores: Indicadores,
    puntos: Puntos,
    perfil: PerfilFinanciero,
) -> str:
    contexto = {
        "indicadores": indicadores.model_dump(),
        "frecuencia_ahorro": data.frecuencia_ahorro.value,
        "puntos": {
            "ahorro": puntos.ahorro,
            "endeudamiento": puntos.endeudamiento,
            "gasto": puntos.gasto,
            "total": puntos.total,
            "maximo": 6,
        },
        "reglas_puntos": {
            "ahorro": "ALTA=2, MEDIA=1, BAJA=0",
            "endeudamiento": "<30%=2, 30-50%=1, >50%=0",
            "gasto": "<50% del ingreso=2, 50-80%=1, >80%=0",
        },
        "perfil": perfil.value,
        "transacciones": [
            {"indice": i, "descripcion": t.descripcion, "valor": t.valor}
            for i, t in enumerate(data.transacciones)
        ],
    }
    return json.dumps(contexto, ensure_ascii=False)


def _extraer_json(contenido: str) -> dict:
    # Algunos modelos envuelven el JSON en ```json ... ``` aunque se pida solo JSON.
    texto = contenido.strip()
    if texto.startswith("```"):
        texto = texto.strip("`").removeprefix("json").strip()
    return json.loads(texto)


async def analizar_con_ia(
    data: AnalisisRequest,
    indicadores: Indicadores,
    puntos: Puntos,
    perfil: PerfilFinanciero,
    *,
    settings: Settings | None = None,
    transport: httpx.AsyncBaseTransport | None = None,
) -> ResultadoIA | None:
    settings = settings or get_settings()
    api_key = settings.openrouter_api_key.get_secret_value() if settings.openrouter_api_key else ""
    if not api_key:
        logger.info("OPENROUTER_API_KEY no configurada: se usa la respuesta de respaldo.")
        return None

    payload = {
        "model": settings.openrouter_model,
        "messages": [
            {"role": "system", "content": SYSTEM_PROMPT},
            {"role": "user", "content": _mensaje_usuario(data, indicadores, puntos, perfil)},
        ],
        "response_format": {"type": "json_object"},
        "temperature": 0.2,
    }
    headers = {"Authorization": f"Bearer {api_key}", "X-Title": settings.app_name}

    try:
        async with httpx.AsyncClient(
            base_url=settings.openrouter_base_url,
            timeout=settings.openrouter_timeout,
            transport=transport,
        ) as client:
            respuesta = await client.post("/chat/completions", json=payload, headers=headers)
            respuesta.raise_for_status()
        contenido = respuesta.json()["choices"][0]["message"]["content"]
        resultado = ResultadoIA.model_validate(_extraer_json(contenido))
    except httpx.TimeoutException:
        logger.warning("OpenRouter no respondió en %ss.", settings.openrouter_timeout)
        return None
    except httpx.HTTPStatusError as exc:
        logger.warning("OpenRouter respondió %s: %s", exc.response.status_code, exc.response.text)
        return None
    except httpx.HTTPError as exc:
        logger.warning("Error de conexión con OpenRouter: %s", exc)
        return None
    except (ValidationError, ValueError, KeyError, IndexError, TypeError, AttributeError) as exc:
        logger.warning("Respuesta de OpenRouter inválida: %s", exc)
        return None

    if len(resultado.categorias) != len(data.transacciones):
        logger.warning(
            "OpenRouter devolvió %s categorías para %s transacciones.",
            len(resultado.categorias),
            len(data.transacciones),
        )
        return None

    return resultado
