from fastapi import APIRouter

from src.schemas.analisis import AnalisisRequest, AnalisisResponse
from src.services.analisis import analizar

router = APIRouter(tags=["analisis"])


@router.post("/resumen-analisis-ia", response_model=AnalisisResponse)
async def resumen_analisis_ia(data: AnalisisRequest) -> AnalisisResponse:
    return await analizar(data)
