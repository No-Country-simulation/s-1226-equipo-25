
# E2-4 - Modelo clasificador de gastos v1

## 1. Objetivo

Desarrollar un primer modelo de clasificación automática de
transacciones de gastos, capaz de predecir la categoría de cada
transacción utilizando sus características disponibles.

El problema se plantea como una tarea de clasificación
multiclase supervisada con 14 categorías.

## 2. Dataset utilizado

Se utilizó el conjunto de transacciones procesadas durante
la etapa E2-3.

Para el entrenamiento se conservaron exclusivamente las
transacciones que cumplen las siguientes condiciones:

- tipo_movimiento = gasto
- estado_transaccion = aprobada

Dataset resultante:

- Registros: 196.972
- Categorías: 14
- Moneda: ARS

Se excluyeron pagos de tarjeta y transferencias que no
representan gastos individuales, para evitar duplicaciones
en la clasificación del consumo.

## 3. Variables del modelo candidato

Variables predictoras:

- monto
- medio_pago
- mes
- dia_semana
- es_fin_de_semana
- recurrente
- tiene_cuotas

Variable objetivo:

- categoria

### Variables excluidas

Se excluyeron identificadores como transaccion_id,
usuario_id y tarjeta_id.

También se excluyeron:

- comercio: auditoría detectó que los 251 comercios
  analizados estaban asociados a una sola categoría.
- descripcion_original: las 410 descripciones no nulas
  analizadas estaban asociadas a una única categoría.
- subcategoria: posible fuga de información respecto
  de la categoría objetivo.
- categoria_original: no se utilizó como predictor.
- entidad_financiera: excluida del modelo inicial.
- variables constantes o redundantes.

Las exclusiones de comercio y descripción buscan evitar
que el modelo dependa de correspondencias directas
presentes en el dataset.

## 4. Preparación y preprocesamiento

Se realizó una división inicial estratificada:

- Entrenamiento: 157.577 registros.
- Prueba: 39.395 registros.
- Proporción: 80/20.
- random_state = 42.

El preprocesamiento se ajustó exclusivamente con los
datos de entrenamiento.

Variables numéricas:
- Imputación de valores faltantes con -1.

Variables categóricas:
- Imputación con el valor más frecuente.
- OneHotEncoder con handle_unknown = ignore.

## 5. Modelo utilizado

Algoritmo: Random Forest Classifier.

Configuración:

- n_estimators = 150
- random_state = 42
- n_jobs = -1
- class_weight = balanced_subsample

Se seleccionó esta configuración como candidato v1
por presentar el mejor F1 macro entre los experimentos
comparados.

## 6. Comparación de experimentos

Se evaluaron cuatro configuraciones:

| Modelo | Accuracy | F1 macro |
|---|---:|---:|
| Con medio_pago y recurrente | 0.8913 | 0.8079 |
| Sin recurrente | 0.8659 | 0.7886 |
| Sin medio_pago | 0.8135 | 0.7271 |
| Sin medio_pago ni recurrente | 0.7426 | 0.6840 |

Se observó que medio_pago y recurrente aportan información
predictiva relevante.

Sin embargo, ambas variables presentan asociaciones
fuertes con determinadas categorías. En particular,
recurrente presenta asociaciones deterministas o casi
deterministas con varias categorías: algunas aparecen
sin recurrencia, mientras que otras presentan recurrencia
en el 100% de sus registros.

Asimismo, medio_pago presenta asociaciones muy fuertes:
algunas categorías aparecen exclusivamente con un medio
de pago determinado.

Estas relaciones podrían reflejar reglas de generación
del dataset sintético y limitar la generalización del
modelo. Por ello, las variables se conservan como
predictoras candidatas, pero sus resultados deben
interpretarse con cautela.

## 7. Validación adicional por usuario

Se realizó una segunda evaluación utilizando
GroupShuffleSplit para separar usuarios completos.

Resultados:

- Usuarios de entrenamiento: 800.
- Usuarios de prueba: 200.
- Usuarios compartidos: 0.
- Registros de entrenamiento: 157.308.
- Registros de prueba: 39.664.

GroupShuffleSplit separó usuarios completos, pero no
garantiza una distribución estratificada de las categorías.
En esta ejecución, las proporciones observadas entre
entrenamiento y prueba presentaron diferencias pequeñas.

### Métricas

| Métrica | Resultado |
|---|---:|
| Accuracy | 0.8920 |
| Precision macro | 0.8132 |
| Recall macro | 0.7985 |
| F1 macro | 0.8043 |
| F1 weighted | 0.8915 |

La diferencia de F1 macro respecto de la división
aleatoria fue de aproximadamente 0.36 puntos porcentuales.

El resultado sugiere estabilidad al evaluar usuarios
no vistos dentro del mismo conjunto de datos.

## 8. Resultados por categoría

| Categoría | F1-score |
|---|---:|
| Alimentación | 0.8524 |
| Deudas y obligaciones financieras | 0.9982 |
| Educación | 1.0000 |
| Entretenimiento | 0.9998 |
| Impuestos | 0.9974 |
| Indumentaria | 0.5044 |
| Mascotas | 0.3531 |
| Salud | 0.8546 |
| Seguros | 1.0000 |
| Servicios | 0.9995 |
| Tecnología | 0.6233 |
| Transporte | 0.7438 |
| Turismo | 0.3333 |
| Vivienda | 1.0000 |

Las métricas por categoría corresponden a la validación
por usuario, utilizando exclusivamente los 39.664
registros del conjunto de prueba.

Las principales dificultades se observaron en Mascotas,
Turismo, Indumentaria y Tecnología.

Turismo cuenta con solamente 82 observaciones en el
conjunto de prueba por usuario, por lo que su métrica
debe interpretarse con cautela.

## 9. Limitaciones y advertencias

- Los datos utilizados pueden contener reglas de
  generación sintéticas que producen asociaciones
  fuertes entre variables y categorías.
- Las métricas casi perfectas de algunas categorías
  requieren auditoría adicional.
- La validación por usuario no reemplaza una evaluación
  temporal ni una validación con datos reales.
- El rendimiento puede variar ante cambios en hábitos,
  comercios, medios de pago y distribución de gastos.
- El modelo no debe considerarse validado para producción.

## 10. Artefacto del modelo

Se exportó el modelo candidato junto con su
preprocesador y los metadatos necesarios para su uso.

Archivo:
- modelo_clasificador_gastos_v1.joblib

El artefacto incluye:
- Modelo Random Forest entrenado.
- Preprocesador ajustado con los datos de entrenamiento.
- Lista de variables predictoras.
- Variable objetivo y clases.
- Configuración del algoritmo.
- Métricas de validación por usuario.

El archivo se cargó nuevamente mediante Joblib y se
verificó su funcionamiento con una predicción sobre
un registro del conjunto de prueba. La categoría
predicha coincidió con la categoría real.

El modelo guardado corresponde al entrenamiento con
los 800 usuarios del conjunto de entrenamiento de la
validación por usuario. No fue reentrenado con la
totalidad de los registros.

## 11. Conclusión

Se obtuvo un primer clasificador multiclase basado
en Random Forest, con un F1 macro de 0.8043 en la
validación por usuario.

El modelo constituye una primera versión experimental
para el proyecto Finance AI.

Se recomienda conservarlo como candidato v1 y continuar
con auditorías de datos, validación temporal y pruebas
con transacciones reales antes de su eventual integración
en producción.
