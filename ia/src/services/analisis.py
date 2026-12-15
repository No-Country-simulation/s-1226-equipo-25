"""Análisis financiero: reglas para el perfil + IA (OpenRouter) para categorías y recomendaciones.

Resumen del flujo de `analizar`:
    1. Calcula el total de gastos y qué porcentaje del ingreso se gasta.
    2. Asigna puntos (0 a 6) según tres factores: ahorro, endeudamiento y gasto.
    3. Convierte los puntos en un perfil (SALUDABLE, EN_OBSERVACION o EN_RIESGO) y una "probabilidad" (confianza en el perfil asignado).
    4. Pide a la IA que categorice cada transacción y redacte recomendaciones.
    5. Si la IA no responde, devuelve la respuesta de respaldo: todos los gastos en "Otros" y una recomendación genérica.
"""

from collections.abc import Sequence

from src.schemas.analisis import (
    AnalisisRequest,
    AnalisisResponse,
    FrecuenciaAhorro,
    Indicadores,
    PerfilFinanciero,
    Puntos,
    Transaccion,
)
from src.services.ia import analizar_con_ia

# Respuesta de respaldo cuando la IA no está disponible.
CATEGORIA_RESPALDO = "Otros"
RECOMENDACION_RESPALDO = (
    "No pudimos generar recomendaciones personalizadas en este momento. "
    "Revisa tus gastos del mes e intenta de nuevo más tarde."
)

# Puntos que aporta la frecuencia de ahorro declarada por el usuario (máx. 2).
PUNTOS_AHORRO = {
    FrecuenciaAhorro.ALTA: 2,
    FrecuenciaAhorro.MEDIA: 1,
    FrecuenciaAhorro.BAJA: 0
}

def calcular_puntos(data: AnalisisRequest, porcentaje_gasto: float) -> Puntos:
    # puntos ahorro
    ahorro = PUNTOS_AHORRO[data.frecuencia_ahorro]
    
    # puntos de nivel de endeudamiento
    if data.nivel_endeudamiento < 30:
        endeudamiento = 2
    elif data.nivel_endeudamiento <= 50:
        endeudamiento = 1
    else:
        endeudamiento = 0

    # puntos de porcentaje de gastos de todas las transacciones
    if porcentaje_gasto < 50:
        gasto = 2
    elif porcentaje_gasto <= 80:
        gasto = 1
    else:
        gasto = 0

    return Puntos(ahorro=ahorro, endeudamiento=endeudamiento, gasto=gasto)


def perfil_desde_puntos(total: int) -> PerfilFinanciero:
    # 5–6 -> SALUDABLE | 3–4 -> EN_OBSERVACION | 0–2 -> EN_RIESGO
    if total >= 5:
        return PerfilFinanciero.SALUDABLE
    if total >= 3:
        return PerfilFinanciero.EN_OBSERVACION
    return PerfilFinanciero.EN_RIESGO


def probabilidad_desde_puntos(total: int) -> float:
    # Confianza simulada: cuanto más lejos de 3 puntos (caso dudoso), más segura.
    # 3 -> 0.60 | 2 o 4 -> 0.73 | 1 o 5 -> 0.87 | 0 o 6 -> 1.00
    return round(0.6 + 0.4 * abs(total - 3) / 3, 2)


def resumir_gastos(
    transacciones: Sequence[Transaccion], categorias: Sequence[str]
) -> dict[str, float]:
    # Suma el valor de cada transacción en su categoría (misma posición en ambas listas).
    # Ej: {"Vivienda": 700.0, "Alimentación": 300.0}
    resumen: dict[str, float] = {}
    for t, categoria in zip(transacciones, categorias, strict=True):
        resumen[categoria] = round(resumen.get(categoria, 0) + t.valor, 2)
    return resumen


async def analizar(data: AnalisisRequest) -> AnalisisResponse:
    # Total gastado y qué porcentaje del ingreso mensual representa.
    total_gastos = round(sum(t.valor for t in data.transacciones), 2)
    porcentaje_gasto = round(total_gastos / data.ingreso_mensual * 100, 2)
    indicadores = Indicadores(
        ingreso_mensual=data.ingreso_mensual,
        total_gastos=total_gastos,
        nivel_endeudamiento=data.nivel_endeudamiento,
        porcentaje_gasto=porcentaje_gasto,
    )

    # Puntos, perfil y probabilidad: siempre por reglas.
    puntos = calcular_puntos(data, porcentaje_gasto)
    perfil = perfil_desde_puntos(puntos.total)

    # Categorías y recomendaciones con IA.
    resultado = await analizar_con_ia(data, indicadores, puntos, perfil)

    # Si la IA falló, respuesta de respaldo.
    if resultado is None:
        categorias = [CATEGORIA_RESPALDO] * len(data.transacciones)
        recomendaciones = [RECOMENDACION_RESPALDO]
        fuente = "respaldo"
    else:
        categorias = resultado.categorias
        recomendaciones = resultado.recomendaciones
        fuente = "ia"

    return AnalisisResponse(
        perfil_financiero=perfil,
        probabilidad=probabilidad_desde_puntos(puntos.total),
        resumen_gastos=resumir_gastos(data.transacciones, categorias),
        indicadores=indicadores,
        recomendaciones=recomendaciones,
        fuente=fuente,
    )
