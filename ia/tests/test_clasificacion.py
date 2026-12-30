import numpy as np
import pytest
from fastapi.testclient import TestClient

from src.main import app
from src.services import clasificador

client = TestClient(app)

TX = {"descripcion": "Supermercado Coto", "valor": 40}
PAYLOAD = {"transacciones": [TX, {"descripcion": "Farmacia Del Pueblo"}]}


class _Modelo:
    classes_ = np.array(["Alimentación", "Salud"])

    def predict_proba(self, textos: list[str]) -> np.ndarray:
        return np.array([[0.8, 0.2]] * len(textos))


@pytest.fixture
def modelo_falso(monkeypatch: pytest.MonkeyPatch) -> None:
    monkeypatch.setattr(
        clasificador,
        "_artefacto",
        {"modelo": _Modelo()},
    )


def test_clasifica_transacciones(modelo_falso: None) -> None:
    response = client.post("/clasificar-transacciones-ia", json=PAYLOAD)
    assert response.status_code == 200
    transacciones = response.json()["transacciones"]
    assert len(transacciones) == 2
    assert transacciones[0] == {
        "descripcion": "Supermercado Coto",
        "valor": 40,
        "categoria": "Alimentación",
        "confianza": 0.8,
        "nivel_confianza": "ALTA",
    }
    assert transacciones[1]["valor"] is None


@pytest.mark.parametrize(
    ("probabilidad", "nivel"),
    [(0.49, "BAJA"), (0.50, "MEDIA"), (0.74, "MEDIA"), (0.75, "ALTA"), (1.0, "ALTA")],
)
def test_nivel_confianza(probabilidad: float, nivel: str) -> None:
    assert clasificador.nivel_confianza(probabilidad) == nivel


def test_sin_modelo_devuelve_503(monkeypatch: pytest.MonkeyPatch) -> None:
    monkeypatch.setattr(clasificador, "_artefacto", None)
    response = client.post("/clasificar-transacciones-ia", json=PAYLOAD)
    assert response.status_code == 503


@pytest.mark.parametrize("cambio", [{"descripcion": ""}, {"valor": "abc"}])
def test_validacion(cambio: dict) -> None:
    payload = {"transacciones": [{**TX, **cambio}]}
    assert client.post("/clasificar-transacciones-ia", json=payload).status_code == 422


def test_lista_vacia() -> None:
    assert (
        client.post("/clasificar-transacciones-ia", json={"transacciones": []}).status_code == 422
    )


def test_falta_descripcion() -> None:
    sin_desc = {"valor": 10}
    response = client.post("/clasificar-transacciones-ia", json={"transacciones": [sin_desc]})
    assert response.status_code == 422
