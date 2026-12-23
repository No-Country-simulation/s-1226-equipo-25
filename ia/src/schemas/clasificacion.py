from pydantic import BaseModel, Field


class TransaccionEntrada(BaseModel):
    """Entrada del modelo `modelo_clasificador_gastos_v2`: se clasifica por la descripción."""

    descripcion: str = Field(min_length=1, description="Descripción original de la transacción")
    valor: float | None = Field(
        default=None, description="Monto de la transacción (el modelo v2 no lo utiliza)"
    )


class ClasificacionRequest(BaseModel):
    transacciones: list[TransaccionEntrada] = Field(min_length=1)


class TransaccionClasificada(BaseModel):
    descripcion: str
    valor: float | None = None
    categoria: str


class ClasificacionResponse(BaseModel):
    transacciones: list[TransaccionClasificada]
