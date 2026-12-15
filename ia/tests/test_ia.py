import asyncio
import json

import httpx

from src.config import Settings
from src.schemas.analisis import AnalisisRequest, Indicadores, PerfilFinanciero, Puntos
from src.services.ia import ResultadoIA, analizar_con_ia

DATA = AnalisisRequest(
    ingreso_mensual=2000,
    nivel_endeudamiento=35,
    frecuencia_ahorro="MEDIA",
    transacciones=[
        {"descripcion": "Alquiler", "valor": 650},
        {"descripcion": "Croquetas perro", "valor": 50},
    ],
)
INDICADORES = Indicadores(
    frecuencia_ahorro="MEDIA", ingreso_mensual=2000, total_gastos=700, nivel_endeudamiento=35
)
PUNTOS = Puntos(ahorro=1, endeudamiento=1, gasto=2)
PERFIL = PerfilFinanciero.EN_OBSERVACION
SETTINGS = Settings(_env_file=None, openrouter_api_key="sk-test", openrouter_timeout=1)


def _respuesta(contenido: str) -> dict:
    return {"choices": [{"message": {"content": contenido}}]}


def _llamar(handler, settings: Settings = SETTINGS) -> ResultadoIA | None:
    transport = httpx.MockTransport(handler)
    return asyncio.run(
        analizar_con_ia(DATA, INDICADORES, PUNTOS, PERFIL, settings=settings, transport=transport)
    )


def test_respuesta_valida() -> None:
    enviado: dict = {}

    def handler(request: httpx.Request) -> httpx.Response:
        enviado["auth"] = request.headers["Authorization"]
        enviado["body"] = json.loads(request.content)
        contenido = json.dumps(
            {"categorias": ["vivienda", " Mascotas "], "recomendaciones": ["Ahorra más."]}
        )
        return httpx.Response(200, json=_respuesta(contenido))

    resultado = _llamar(handler)
    assert resultado is not None
    assert resultado.categorias == ["Vivienda", "Mascotas"]
    assert resultado.recomendaciones == ["Ahorra más."]
    assert enviado["auth"] == "Bearer sk-test"
    assert enviado["body"]["model"] == SETTINGS.openrouter_model
    assert "Croquetas perro" in enviado["body"]["messages"][1]["content"]


def test_json_dentro_de_bloque_de_codigo() -> None:
    contenido = '```json\n{"categorias": ["Vivienda", "Mascotas"], "recomendaciones": ["x"]}\n```'
    resultado = _llamar(lambda r: httpx.Response(200, json=_respuesta(contenido)))
    assert resultado is not None
    assert resultado.categorias == ["Vivienda", "Mascotas"]


def test_sin_api_key_no_llama() -> None:
    def handler(request: httpx.Request) -> httpx.Response:
        raise AssertionError("no debería llamar a OpenRouter")

    sin_key = Settings(_env_file=None, openrouter_api_key="")
    assert _llamar(handler, settings=sin_key) is None


def test_timeout() -> None:
    def handler(request: httpx.Request) -> httpx.Response:
        raise httpx.ReadTimeout("lento", request=request)

    assert _llamar(handler) is None


def test_error_http() -> None:
    assert _llamar(lambda r: httpx.Response(429, json={"error": "rate limit"})) is None


def test_json_invalido() -> None:
    assert _llamar(lambda r: httpx.Response(200, json=_respuesta("no es json"))) is None


def test_contenido_nulo() -> None:
    assert _llamar(lambda r: httpx.Response(200, json=_respuesta(None))) is None


def test_cantidad_de_categorias_distinta() -> None:
    contenido = json.dumps({"categorias": ["Vivienda"], "recomendaciones": ["x"]})
    assert _llamar(lambda r: httpx.Response(200, json=_respuesta(contenido))) is None


def test_sin_recomendaciones() -> None:
    contenido = json.dumps({"categorias": ["Vivienda", "Mascotas"], "recomendaciones": []})
    assert _llamar(lambda r: httpx.Response(200, json=_respuesta(contenido))) is None
