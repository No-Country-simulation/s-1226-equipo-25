from enum import StrEnum
from typing import Literal

from pydantic import BaseModel, Field, field_validator


class FrecuenciaAhorro(StrEnum):
    ALTA = "ALTA"
    MEDIA = "MEDIA"
    BAJA = "BAJA"


class PerfilFinanciero(StrEnum):
    SALUDABLE = "SALUDABLE"
    EN_OBSERVACION = "EN_OBSERVACION"
    EN_RIESGO = "EN_RIESGO"


class Transaccion(BaseModel):
    descripcion: str = Field(min_length=1)
    valor: float = Field(ge=0)


class AnalisisRequest(BaseModel):
    ingreso_mensual: float = Field(gt=0)
    nivel_endeudamiento: float = Field(ge=0, le=100, description="Porcentaje del ingreso (0-100)")
    frecuencia_ahorro: FrecuenciaAhorro
    transacciones: list[Transaccion] = Field(default_factory=list)

    @field_validator("frecuencia_ahorro", mode="before")
    @classmethod
    def normalizar_frecuencia(cls, v: object) -> object:
        return v.strip().upper() if isinstance(v, str) else v


class Indicadores(BaseModel):
    ingreso_mensual: float
    total_gastos: float
    nivel_endeudamiento: float
    porcentaje_gasto: float


class Puntos(BaseModel):
    """Desglose de los puntos por factor (cada uno 0-2, total 0-6)."""

    ahorro: int
    endeudamiento: int
    gasto: int

    @property
    def total(self) -> int:
        return self.ahorro + self.endeudamiento + self.gasto


class AnalisisResponse(BaseModel):
    indicadores: Indicadores
    perfil_financiero: PerfilFinanciero
    probabilidad: float
    recomendaciones: list[str]
    resumen_gastos: dict[str, float]
    fuente: Literal["ia", "respaldo"] = Field(
        description="'ia' si categorías y recomendaciones vienen de OpenRouter; "
        "'respaldo' si la IA no respondió y se usó la respuesta mínima."
    )
