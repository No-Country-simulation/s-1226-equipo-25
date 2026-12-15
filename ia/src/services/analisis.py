"""Análisis financiero basado en reglas.

Punto de reemplazo: cuando exista el modelo de IA, sustituir `analizar` manteniendo
el mismo contrato (AnalisisRequest -> AnalisisResponse).
"""

from src.schemas.analisis import (
    AnalisisRequest,
    AnalisisResponse,
    FrecuenciaAhorro,
    Indicadores,
    PerfilFinanciero,
)

CATEGORIAS: dict[str, tuple[str, ...]] = {
    "Alimentación": ("supermercado", "mercado", "restaurante", "comida", "delivery", "cafe"),
    "Transporte": ("uber", "taxi", "gasolina", "combustible", "bus", "metro", "peaje"),
    "Vivienda": ("alquiler", "arriendo", "hipoteca", "luz", "agua", "gas", "internet"),
    "Salud": ("farmacia", "medico", "clinica", "hospital", "seguro"),
    "Entretenimiento": ("netflix", "spotify", "cine", "juego", "suscripcion"),
    "Educación": ("curso", "universidad", "colegio", "libro"),
}

PUNTOS_AHORRO = {FrecuenciaAhorro.ALTA: 2, FrecuenciaAhorro.MEDIA: 1, FrecuenciaAhorro.BAJA: 0}


def clasificar(descripcion: str) -> str:
    texto = descripcion.lower()
    for categoria, claves in CATEGORIAS.items():
        if any(clave in texto for clave in claves):
            return categoria
    return "Otros"


def analizar(data: AnalisisRequest) -> AnalisisResponse:
    resumen: dict[str, float] = {}
    for t in data.transacciones:
        categoria = clasificar(t.descripcion)
        resumen[categoria] = round(resumen.get(categoria, 0) + t.valor, 2)

    total_gastos = round(sum(resumen.values()), 2)
    porcentaje_gasto = round(total_gastos / data.ingreso_mensual * 100, 2)

    puntos = PUNTOS_AHORRO[data.frecuencia_ahorro]
    puntos += 2 if data.nivel_endeudamiento < 30 else 1 if data.nivel_endeudamiento <= 50 else 0
    puntos += 2 if porcentaje_gasto < 50 else 1 if porcentaje_gasto <= 80 else 0

    if puntos >= 5:
        perfil = PerfilFinanciero.SALUDABLE
    elif puntos >= 3:
        perfil = PerfilFinanciero.EN_OBSERVACION
    else:
        perfil = PerfilFinanciero.EN_RIESGO

    recomendaciones: list[str] = []
    if data.nivel_endeudamiento > 50:
        recomendaciones.append(
            "Tu endeudamiento supera el 50% del ingreso: prioriza reducir deudas."
        )
    elif data.nivel_endeudamiento >= 30:
        recomendaciones.append("Mantén tu endeudamiento por debajo del 30% de tu ingreso.")
    if porcentaje_gasto > 80:
        recomendaciones.append(
            "Tus gastos superan el 80% de tu ingreso: revisa gastos no esenciales."
        )
    if data.frecuencia_ahorro is not FrecuenciaAhorro.ALTA:
        recomendaciones.append(
            "Automatiza un ahorro fijo de al menos el 10% de tu ingreso mensual."
        )
    if resumen:
        mayor = max(resumen, key=resumen.__getitem__)
        recomendaciones.append(
            f"Tu mayor gasto es en {mayor}: establece un presupuesto para esa categoría."
        )
    if not recomendaciones:
        recomendaciones.append("Buen manejo financiero: considera invertir tu excedente.")

    return AnalisisResponse(
        perfil_financiero=perfil,
        probabilidad=round(0.6 + 0.4 * abs(puntos - 3) / 3, 2),
        resumen_gastos=resumen,
        indicadores=Indicadores(
            ingreso_mensual=data.ingreso_mensual,
            total_gastos=total_gastos,
            nivel_endeudamiento=data.nivel_endeudamiento,
            porcentaje_gasto=porcentaje_gasto,
        ),
        recomendaciones=recomendaciones,
    )
