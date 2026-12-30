from functools import lru_cache
from pathlib import Path

from pydantic import SecretStr
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=".env", env_file_encoding="utf-8", extra="ignore")

    app_name: str = "FinanceAI IA"
    environment: str = "development"
    cors_origins: list[str] = ["http://localhost:3000", "http://localhost:8080"]

    # URL (Oracle Object Storage) de la que se descarga el modelo al arrancar.
    # Si falla o no está definida, se usa el archivo local `modelo_clasificador_path`.
    model_oracle_url: SecretStr | None = None
    model_oracle_timeout: float = 60.0

    # Copia local del modelo (por defecto, data/ en la raíz del repo).
    modelo_clasificador_path: Path = (
        Path(__file__).resolve().parents[2]
        / "data"
        / "raw"
        / "modelo_clasificador_gastos_v2.joblib"
    )

    # OpenRouter: sin API key el análisis responde con la respuesta de respaldo.
    openrouter_api_key: SecretStr | None = None
    openrouter_model: str = "meta/muse-ember-1.1:free"
    openrouter_base_url: str = "https://openrouter.ai/api/v1"
    openrouter_timeout: float = 20.0


@lru_cache
def get_settings() -> Settings:
    return Settings()
