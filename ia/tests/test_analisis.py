from fastapi.testclient import TestClient

from src.main import app

client = TestClient(app)

PAYLOAD = {
    "ingreso_mensual": 2000.1,
    "nivel_endeudamiento": 100,
    "frecuencia_ahorro": "ALTA",
    "transacciones": [{"descripcion": "Supermercado", "valor": 1}],
}


def test_resumen_analisis_ia() -> None:
    response = client.post("/resumen-analisis-ia", json=PAYLOAD)
    assert response.status_code == 200
    body = response.json()
    assert body["resumen_gastos"] == {"Alimentación": 1.0}
    assert body["indicadores"]["total_gastos"] == 1.0
    assert body["perfil_financiero"] in {"SALUDABLE", "EN_OBSERVACION", "EN_RIESGO"}
    assert body["recomendaciones"]


def test_frecuencia_case_insensitive() -> None:
    response = client.post("/resumen-analisis-ia", json={**PAYLOAD, "frecuencia_ahorro": "media"})
    assert response.status_code == 200


def test_valida_entrada() -> None:
    invalid = {**PAYLOAD, "nivel_endeudamiento": 150, "frecuencia_ahorro": "X"}
    response = client.post("/resumen-analisis-ia", json=invalid)
    assert response.status_code == 422
