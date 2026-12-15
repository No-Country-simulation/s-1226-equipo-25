import pytest


@pytest.fixture(autouse=True)
def sin_ia(monkeypatch: pytest.MonkeyPatch) -> None:
    """Por defecto los tests no llaman a OpenRouter: la IA "no responde" (respaldo)."""

    async def _sin_ia(*args: object, **kwargs: object) -> None:
        return None

    monkeypatch.setattr("src.services.analisis.analizar_con_ia", _sin_ia)
