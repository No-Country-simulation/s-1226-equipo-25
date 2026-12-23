
FINANCE AI - FA-24
EDA, LIMPIEZA Y FEATURE ENGINEERING

DATASET ANALÍTICO
- 1.000 usuarios.
- 78 columnas.
- Una fila por usuario.
- Sin duplicados.
- Sin valores faltantes.

DATASET DE AUDITORÍA
- 1.000 usuarios.
- 79 columnas.
- Conserva fecha_alta_original para trazabilidad.

LIMPIEZA
- Se eliminaron 294 filas duplicadas exactas de transacciones.
- Se normalizaron los importes monetarios.
- Se normalizaron los medios de pago.
- Se recuperaron 1.086 categorías mediante subcategorías.
- Se conservaron los valores faltantes no recuperables.
- Se normalizaron las fechas no ambiguas.
- Durante la etapa inicial de EDA se identificaron 471 registros sin fecha utilizable en la columna `fecha`.
- Los valores originales se conservaron en `fecha_original`, sin modificar el dataset de origen.
- Posteriormente, durante E2-5, se recuperaron las 471 fechas faltantes a partir de `fecha_original`, utilizando el criterio de parseo `format="mixed", dayfirst=True`.
- La recuperación fue auditada: 471 fechas recuperadas, 0 fechas nulas restantes y 0 modificaciones en las fechas que ya estaban completas.
- El dataset original permaneció intacto. La versión corregida se utilizó como copia de trabajo para los análisis temporales de E2-5.

FEATURE ENGINEERING
- Variables temporales.
- Indicadores financieros por transacción.
- Agregaciones por usuario.
- Montos y proporciones de gastos por categoría.
- Clasificación analítica de ingresos.
- Indicadores de ingresos regulares, extraordinarios,
  eventuales y pendientes.

CRITERIOS
- Los agregados financieros utilizan transacciones aprobadas.
- Los gastos se calculan exclusivamente con tipo_movimiento = gasto.
- Los ingresos se calculan exclusivamente con tipo_movimiento = ingreso.
- Pagos de tarjeta y transferencias se mantienen separados.
- Se evita la doble contabilización de movimientos internos.

LIMITACIONES
- Los ingresos regulares son una clasificación analítica,
  no una validación de periodicidad mensual.
- Los importes mensuales estimados son acumulados anuales
  divididos por 12.
- El balance ingresos-gastos no representa saldo bancario.
- Las fechas ambiguas no participan en análisis temporales.
- La muestra de usuarios tiene concentración en Buenos Aires y CABA.
