"""Clasificador de gastos: usa el modelo entrenado `modelo_clasificador_gastos_v2.joblib`.

Pipeline TF-IDF de caracteres + regresión logística: clasifica por `descripcion`
(`valor` se acepta pero el modelo no lo utiliza).
"""

import logging
import sys
from pathlib import Path
from typing import Any

import joblib

from src.config import get_settings
from src.schemas.clasificacion import (
    ClasificacionRequest,
    ClasificacionResponse,
    TransaccionClasificada,
)
from src.services import normalizacion

logger = logging.getLogger(__name__)

_artefacto: dict[str, Any] | None = None


class ModeloNoDisponibleError(RuntimeError):
    pass


def cargar_modelo(ruta: Path | None = None) -> None:
    """Carga el modelo en memoria (se llama al arrancar la app)."""
    global _artefacto
    ruta = ruta or get_settings().modelo_clasificador_path
    if not ruta.is_file():
        raise ModeloNoDisponibleError(f"No existe el modelo en {ruta}")
    # El pickle referencia `normalizacion_v2.normalizar_descripcion` (módulo no entregado).
    sys.modules.setdefault("normalizacion_v2", normalizacion)
    _artefacto = joblib.load(ruta)
    logger.info("Modelo de clasificación cargado desde %s", ruta)


def clasificar(request: ClasificacionRequest) -> ClasificacionResponse:
    if _artefacto is None:
        raise ModeloNoDisponibleError("El modelo de clasificación no está cargado")

    textos = [t.descripcion for t in request.transacciones]
    modelo = _artefacto["modelo"]
    proba = modelo.predict_proba(textos)
    clases = [str(c) for c in modelo.classes_]

    return ClasificacionResponse(
        transacciones=[
            TransaccionClasificada(
                descripcion=t.descripcion,
                valor=t.valor,
                categoria=clases[p.argmax()],
            )
            for t, p in zip(request.transacciones, proba)
        ]
    )
