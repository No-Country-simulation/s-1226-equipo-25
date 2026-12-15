import pytest
from fastapi.testclient import TestClient

from src.main import app
from src.services.analisis import CATEGORIA_RESPALDO, RECOMENDACION_RESPALDO
from src.services.ia import ResultadoIA

client = TestClient(app)

PAYLOAD = {
    "ingreso_mensual": 2000,
    "nivel_endeudamiento": 35,
    "frecuencia_ahorro": "MEDIA",
    "transacciones": [
        {"descripcion": "Alquiler", "valor": 650},
        {"descripcion": "Médico", "valor": 100},
        {"descripcion": "Comida del perro", "valor": 50},
    ],
}


def test_respaldo_sin_ia() -> None:
    response = client.post("/resumen-analisis-ia", json=PAYLOAD)
    assert response.status_code == 200
    body = response.json()
    assert body["fuente"] == "respaldo"
    assert body["resumen_gastos"] == {CATEGORIA_RESPALDO: 800.0}
    assert body["recomendaciones"] == [RECOMENDACION_RESPALDO]
    assert body["indicadores"]["total_gastos"] == 800.0
    assert body["indicadores"]["porcentaje_gasto"] == 40.0
    # ahorro MEDIA=1 + deuda 35%=1 + gasto 40%=2 -> 4 puntos
    assert body["perfil_financiero"] == "EN_OBSERVACION"
    assert body["probabilidad"] == 0.73


def test_usa_respuesta_de_ia(monkeypatch: pytest.MonkeyPatch) -> None:
    async def _ia(*args: object, **kwargs: object) -> ResultadoIA:
        return ResultadoIA(
            categorias=["Vivienda", "salud", "Mascotas"],
            recomendaciones=["Reduce tu deuda por debajo del 30%."],
        )

    monkeypatch.setattr("src.services.analisis.analizar_con_ia", _ia)
    body = client.post("/resumen-analisis-ia", json=PAYLOAD).json()
    assert body["fuente"] == "ia"
    assert body["resumen_gastos"] == {"Vivienda": 650.0, "Salud": 100.0, "Mascotas": 50.0}
    assert body["recomendaciones"] == ["Reduce tu deuda por debajo del 30%."]
    # El perfil no depende de la IA.
    assert body["perfil_financiero"] == "EN_OBSERVACION"


def test_sin_transacciones() -> None:
    body = client.post("/resumen-analisis-ia", json={**PAYLOAD, "transacciones": []}).json()
    assert body["resumen_gastos"] == {}
    assert body["indicadores"]["total_gastos"] == 0


def test_frecuencia_case_insensitive() -> None:
    response = client.post("/resumen-analisis-ia", json={**PAYLOAD, "frecuencia_ahorro": "media"})
    assert response.status_code == 200


def test_valida_entrada() -> None:
    invalid = {**PAYLOAD, "nivel_endeudamiento": 150, "frecuencia_ahorro": "X"}
    response = client.post("/resumen-analisis-ia", json=invalid)
    assert response.status_code == 422
