# E2-5 — Validación de umbrales del perfil (RN-003)

**Proyecto:** Finance AI — FA-24
**Responsable:** Hernán
**Tipo de trabajo:** Data Science / Validación de reglas de negocio
**Estado:** Análisis y validaciones técnicas completados. Pendiente de confirmación de una interpretación del umbral de datos completados.

---

## 1. Objetivo y alcance

El objetivo de E2-5 es validar el comportamiento de los umbrales definidos en la regla de negocio RN-003 sobre el dataset de usuarios.

Se evalúa la distribución de los indicadores financieros, la asignación de perfiles, los casos próximos a los límites de clasificación y el impacto de recuperar fechas faltantes.

De acuerdo con la decisión acordada por el equipo el 18/12, el perfil se determina mediante reglas de negocio en Backend. No se entrena un modelo de Machine Learning para predecir perfiles.

## 2. Fuentes de datos

Se utilizaron las siguientes tablas de trabajo:

- `usuarios_features_final`: 1.000 usuarios y 78 columnas.
- `transacciones_limpias`: 235.826 transacciones y 36 columnas.
- `transacciones_e2_5`: copia de trabajo con las fechas faltantes recuperadas.
- `usuarios_e2_5`: copia de usuarios con los indicadores necesarios para RN-003.
- `gastos_mensuales_e2_5`: agregación mensual de gastos.
- `indicador_gastos_usuario`: indicador de gastos calculado por usuario.
- `perfiles_e2_5`: clasificación final de perfiles.

Los datasets originales se conservaron sin modificaciones. Los análisis se realizaron sobre copias de trabajo.

## 3. Reglas de negocio utilizadas

Se aplicaron los criterios confirmados por el equipo para RN-003.

### 3.1 Indicador de endeudamiento

Fuente: `porcentaje_endeudamiento`, proveniente de los datos de usuarios.

| Condición | Indicador |
|---|---|
| Menor o igual a 20 % | Verde |
| Mayor a 20 % y menor o igual a 35 % | Amarillo |
| Mayor a 35 % | Rojo |

El nivel de endeudamiento se toma del campo declarado correspondiente a RN-015. No se recalcula a partir de las transacciones ni se reemplaza por `tiene_credito_personal`.

### 3.2 Indicador de ahorro

Se realizó la siguiente correspondencia entre la frecuencia de ahorro original y los niveles de RN-003:

| Frecuencia original | Nivel | Indicador |
|---|---|---|
| Mensual | Alta | Verde |
| Quincenal | Alta | Verde |
| Ocasional | Media | Verde |
| Nunca | Baja | Amarillo |

La regla no contempla un nivel rojo para este indicador.

### 3.3 Indicador de gastos sobre ingresos

Se utilizó la relación entre gastos mensuales e ingreso mensual neto.

Criterios:

| Condición | Indicador |
|---|---|
| Menor o igual a 70 % | Verde |
| Mayor a 70 % y menor o igual a 90 % | Amarillo |
| Mayor a 90 % | Rojo |

Para construir el indicador se consideraron exclusivamente transacciones aprobadas cuyo `tipo_movimiento` es `gasto`.

Se excluyeron ingresos, pagos de tarjeta y transferencias, evitando contabilizar movimientos que no corresponden a gastos.

Las cuotas se contabilizaron una sola vez en el mes registrado.

**Criterio metodológico aplicado:** se construyó una serie de 12 meses por usuario, se calcularon los gastos mensuales y se obtuvo el promedio de esos 12 meses. Ese promedio se dividió por `ingreso_mensual_neto`.

Este procedimiento representa una estimación del gasto mensual promedio respecto del ingreso mensual neto. La utilización del promedio de los 12 meses es una decisión de operacionalización del análisis y no debe confundirse con un umbral adicional definido por RN-003.

Se verificó que los 1.000 usuarios tuvieran ingreso mensual neto disponible y positivo, y que cada usuario contara con los 12 meses del período analizado.

## 4. Reglas de asignación del perfil

La clasificación se realizó mediante las siguientes reglas:

- **Saludable:** los tres indicadores están en verde.
- **En riesgo:** al menos un indicador está en rojo, o los tres indicadores están en amarillo.
- **En observación:** todas las demás combinaciones.

Un único indicador rojo es suficiente para asignar el perfil En riesgo.

La clasificación se implementó mediante una función determinística de reglas, no mediante un modelo predictivo.

## 5. Distribución de los indicadores

La población analizada fue de 1.000 usuarios.

### 5.1 Endeudamiento

| Indicador | Usuarios | Porcentaje |
|---|---:|---:|
| Verde | 435 | 43,5 % |
| Amarillo | 296 | 29,6 % |
| Rojo | 269 | 26,9 % |
| **Total** | **1.000** | **100 %** |

### 5.2 Ahorro

| Indicador | Usuarios | Porcentaje |
|---|---:|---:|
| Verde | 692 | 69,2 % |
| Amarillo | 308 | 30,8 % |
| Rojo | 0 | 0 % |
| **Total** | **1.000** | **100 %** |

### 5.3 Gastos sobre ingresos

| Indicador | Usuarios | Porcentaje |
|---|---:|---:|
| Verde | 319 | 31,9 % |
| Amarillo | 202 | 20,2 % |
| Rojo | 479 | 47,9 % |
| **Total** | **1.000** | **100 %** |

La distribución muestra una proporción importante de usuarios cuyo gasto mensual promedio supera el 90 % de su ingreso mensual neto.

## 6. Distribución final de perfiles

Aplicando RN-003 sobre los tres indicadores:

| Perfil | Usuarios | Porcentaje |
|---|---:|---:|
| Saludable | 162 | 16,2 % |
| En observación | 235 | 23,5 % |
| En riesgo | 603 | 60,3 % |
| **Total** | **1.000** | **100 %** |

No se encontraron perfiles nulos ni usuarios sin clasificar.

La distribución refleja las reglas acordadas: la presencia de un indicador rojo determina el perfil En riesgo, incluso cuando los otros dos indicadores están en verde.

## 7. Validación de combinaciones

Se revisaron las combinaciones observadas de los tres indicadores.

Resultados relevantes:

- Verde / Verde / Verde: 162 usuarios, clasificados como Saludable.
- Amarillo / Amarillo / Amarillo: 17 usuarios, clasificados como En riesgo.
- Las combinaciones que contienen al menos un rojo fueron clasificadas como En riesgo.
- Las restantes combinaciones sin rojo, excepto Verde / Verde / Verde y Amarillo / Amarillo / Amarillo, fueron clasificadas como En observación.

Se verificó la correspondencia entre las combinaciones y las reglas de asignación. No se identificaron inconsistencias en la clasificación.

## 8. Validación de umbrales y casos límite

Se analizaron valores próximos a los límites de cada indicador.

### 8.1 Endeudamiento

- Usuarios exactamente en 20 %: 1.
- Usuarios exactamente en 35 %: 3.
- Usuarios entre 19 % y 21 %: 34.
- Usuarios entre 34 % y 36 %: 40.

Los valores iguales a 20 % se clasifican como verdes y los iguales a 35 % como amarillos, conforme a los límites inclusivos definidos.

### 8.2 Gastos sobre ingresos

- Usuarios exactamente en 70 %: 0.
- Usuarios exactamente en 90 %: 0.
- Usuarios entre 69 % y 71 %: 17.
- Usuarios entre 89 % y 91 %: 14.

Se verificaron ejemplos cercanos a ambos límites:

| Valor del indicador | Resultado esperado | Resultado obtenido |
|---:|---|---|
| 69,9174 % | Verde | Verde |
| 70,0297 % | Amarillo | Amarillo |
| 89,8558 % | Amarillo | Amarillo |
| 90,0741 % | Rojo | Rojo |

No se detectaron errores en los casos revisados.

## 9. Auditoría de fechas faltantes

Durante la etapa de EDA se habían identificado 471 registros sin fecha utilizable en la columna `fecha`.

Para E2-5 se recuperaron esas fechas a partir de `fecha_original`, mediante el criterio de parseo `format="mixed", dayfirst=True`.

La recuperación se realizó sobre una copia de trabajo.

### 9.1 Resultados de la auditoría

| Control | Resultado |
|---|---:|
| Transacciones analizadas | 235.826 |
| Fechas recuperadas | 471 |
| Porcentaje de fechas recuperadas | 0,20 % |
| Fechas nulas restantes | 0 |
| Fechas originales completas modificadas | 0 |
| Usuarios con al menos una fecha recuperada | 368 |

Los 471 registros representan el 0,20 % del total de transacciones.

### 9.2 Gastos aprobados afectados

Dentro de los gastos aprobados:

- Gastos aprobados analizados: 196.972.
- Gastos aprobados con fecha faltante recuperada: 380.
- Proporción afectada: 0,193 %.
- Gastos aprobados sin fecha después de la recuperación: 0.

Los 380 gastos corresponden a registros de transacciones; no deben confundirse con los 471 registros recuperados del conjunto completo de movimientos.

### 9.3 Criterios de integridad

Se verificó que:

- Todas las fechas faltantes identificadas fueron recuperadas.
- No quedaron fechas nulas en la copia corregida.
- Las fechas que ya estaban completas permanecieron sin cambios.
- El dataset original permaneció intacto.
- La versión corregida se utilizó únicamente como copia de trabajo.

La recuperación se realizó a partir de información original disponible. No fue una imputación estadística.

## 10. Interpretación del umbral de datos completados

El equipo acordó los siguientes criterios para el tratamiento de datos faltantes:

- Conservar el valor original y marcar cada registro completado.
- No completar más del 5 % de una variable.
- Si se supera ese límite, excluir la variable de la asignación del perfil.
- No superar el 10 % de registros con algún dato completado; si se supera, informar el análisis como realizado con datos completados.
- Comparar los perfiles antes y después de las completaciones.

En el caso de las fechas:

- La proporción de transacciones completadas fue 471 / 235.826, aproximadamente 0,20 %.
- La proporción de usuarios con al menos una fecha completada fue 368 / 1.000, equivalente al 36,8 %.

**Criterio de interpretación pendiente de confirmación:** para evaluar el límite del 10 %, se utilizó como unidad de análisis la transacción, dado que la variable completada (`fecha`) pertenece al nivel de transacción. Bajo esta interpretación, el porcentaje es 0,20 %.

Si el equipo considera que la unidad del límite del 10 % debe ser el usuario, la proporción sería 36,8 % y el umbral se superaría.

Por lo tanto, el cumplimiento del límite del 10 % no debe considerarse definitivamente cerrado hasta confirmar con el equipo cuál es la unidad de registro prevista en esa regla.

La proporción de fechas completadas respecto del total de transacciones sí se encuentra por debajo del límite del 5 % por variable.

## 11. Impacto de la recuperación sobre los perfiles

Se compararon los perfiles calculados antes y después de recuperar las fechas.

| Perfil | Antes de recuperar | Después de recuperar |
|---|---:|---:|
| Saludable | 162 | 162 |
| En observación | 237 | 235 |
| En riesgo | 601 | 603 |
| **Total** | **1.000** | **1.000** |

Se identificaron dos usuarios que cambiaron de perfil:

- Dos usuarios: En observación → En riesgo.

En total, 2 de 1.000 usuarios cambiaron de perfil, equivalente al 0,2 %.

La recuperación de fechas tuvo un impacto acotado sobre la distribución general, aunque modificó la clasificación de esos dos usuarios.

## 12. Controles temporales finales

Se verificó la cobertura temporal del análisis:

- Primer mes: enero de 2025.
- Último mes: diciembre de 2025.
- Usuarios analizados: 1.000.
- Meses únicos por usuario: 12.
- Valores mensuales de gasto negativos: 0.
- Valores mensuales nulos: 0.
- Indicadores de gasto sin clasificar: 0.

La distribución final de perfiles se mantuvo en 162 Saludables, 235 En observación y 603 En riesgo.

## 13. Limitaciones y consideraciones

1. Los perfiles se determinan mediante reglas de negocio y no representan predicciones de un modelo de Machine Learning.
2. El indicador de gastos utiliza el promedio de 12 meses como estimación del gasto mensual promedio.
3. La recuperación de fechas se realizó desde `fecha_original`; la auditoría confirma consistencia estructural y conservación de los valores completos, pero no constituye una validación independiente de la interpretación semántica de cada fecha ambigua.
4. La unidad de registro del umbral del 10 % requiere confirmación del equipo.
5. La distribución de perfiles depende directamente de los umbrales y criterios definidos en RN-003.

## 14. Conclusiones y criterios de aceptación

Se completaron las siguientes validaciones:

- Distribución de los tres indicadores documentada.
- Distribución de perfiles documentada.
- Combinaciones de indicadores revisadas.
- Casos próximos a los umbrales evaluados.
- Integridad de la recuperación de fechas auditada.
- Impacto de las fechas recuperadas sobre los perfiles cuantificado.
- Dataset original preservado.

No se identificaron errores de clasificación en los casos límite revisados ni inconsistencias en las combinaciones observadas.

Con la evidencia obtenida, no se propone modificar los umbrales de RN-003 en esta etapa. La distribución observada, por sí sola, no demuestra que los límites deban cambiarse.

**Pendiente para cierre formal:** confirmar con el equipo si el umbral del 10 % de registros con datos completados se mide por transacción o por usuario.

Una vez resuelta esa interpretación, la documentación permitirá cerrar la validación de E2-5 y presentar los resultados para revisión del equipo.
