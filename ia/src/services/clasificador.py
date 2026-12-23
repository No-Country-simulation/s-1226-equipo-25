"""Clasificador de gastos: usa el modelo entrenado `modelo_clasificador_gastos_v2.joblib`.

Pipeline TF-IDF de caracteres + regresión logística: clasifica por `descripcion`
(`valor` se acepta pero el modelo no lo utiliza).
"""

import logging
import sys
from pathlib import Path
from typing import Any

import httpx
import joblib

from src.config import get_settings
from src.schemas.clasificacion import (
    ClasificacionRequest,
    ClasificacionResponse,
    NivelConfianza,
    TransaccionClasificada,
)
from src.services import normalizacion

logger = logging.getLogger(__name__)

_artefacto: dict[str, Any] | None = None


class ModeloNoDisponibleError(RuntimeError):
    pass


def nivel_confianza(probabilidad: float) -> NivelConfianza:
    if probabilidad >= 0.75:
        return NivelConfianza.ALTA
    if probabilidad >= 0.50:
        return NivelConfianza.MEDIA
    return NivelConfianza.BAJA


def descargar_modelo(
    url: str, destino: Path, timeout: float, transport: httpx.BaseTransport | None = None
) -> None:
    """Descarga el modelo desde la nube a `destino` (de forma atómica)."""
    destino.parent.mkdir(parents=True, exist_ok=True)
    temporal = destino.with_suffix(destino.suffix + ".part")
    with httpx.Client(timeout=timeout, follow_redirects=True, transport=transport) as client:
        with client.stream("GET", url) as respuesta:
            respuesta.raise_for_status()
            with temporal.open("wb") as f:
                for chunk in respuesta.iter_bytes():
                    f.write(chunk)
    temporal.replace(destino)


def cargar_modelo(ruta: Path | None = None) -> None:
    """Descarga (si hay URL) y carga el modelo en memoria al arrancar la app."""
    global _artefacto
    settings = get_settings()
    ruta = ruta or settings.modelo_clasificador_path
    if settings.model_oracle_url:
        try:
            descargar_modelo(
                settings.model_oracle_url.get_secret_value(), ruta, settings.model_oracle_timeout
            )
            logger.info("Modelo descargado desde la nube a %s", ruta)
        except (httpx.HTTPError, OSError) as exc:
            # No se registra la URL: contiene un token de acceso.
            logger.warning(
                "No se pudo descargar el modelo (%s); se usa la copia local.", type(exc).__name__
            )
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

    resultados = []
    for t, p in zip(request.transacciones, proba, strict=True):
        confianza = float(p.max())
        resultados.append(
            TransaccionClasificada(
                descripcion=t.descripcion,
                valor=t.valor,
                categoria=clases[p.argmax()],
                confianza=round(confianza, 4),
                nivel_confianza=nivel_confianza(confianza),
            )
        )
    return ClasificacionResponse(transacciones=resultados)
