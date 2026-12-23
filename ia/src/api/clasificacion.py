from fastapi import APIRouter, HTTPException

from src.schemas.clasificacion import ClasificacionRequest, ClasificacionResponse
from src.services.clasificador import ModeloNoDisponibleError, clasificar

router = APIRouter(tags=["clasificacion"])


@router.post("/clasificar-transacciones-ia", response_model=ClasificacionResponse)
def clasificar_transacciones(data: ClasificacionRequest) -> ClasificacionResponse:
    try:
        return clasificar(data)
    except ModeloNoDisponibleError as exc:
        raise HTTPException(status_code=503, detail=str(exc)) from exc
