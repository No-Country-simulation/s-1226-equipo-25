from enum import StrEnum

from pydantic import BaseModel, Field


class TransaccionEntrada(BaseModel):
    """Entrada del modelo `modelo_clasificador_gastos_v2`: se clasifica por la descripción."""

    descripcion: str = Field(min_length=1, description="Descripción original de la transacción")
    valor: float | None = Field(
        default=None, description="Monto de la transacción (el modelo v2 no lo utiliza)"
    )


class ClasificacionRequest(BaseModel):
    transacciones: list[TransaccionEntrada] = Field(min_length=1)


class NivelConfianza(StrEnum):
    BAJA = "BAJA"  # < 0.50
    MEDIA = "MEDIA"  # 0.50 a 0.74
    ALTA = "ALTA"  # >= 0.75


class TransaccionClasificada(BaseModel):
    descripcion: str
    valor: float | None = None
    categoria: str
    confianza: float = Field(description="Probabilidad de la categoría (0 a 1)")
    nivel_confianza: NivelConfianza


class ClasificacionResponse(BaseModel):
    transacciones: list[TransaccionClasificada]
