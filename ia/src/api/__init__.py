from fastapi import APIRouter

from src.api import analisis, clasificacion, health

api_router = APIRouter()
api_router.include_router(health.router)
api_router.include_router(analisis.router)
api_router.include_router(clasificacion.router)
