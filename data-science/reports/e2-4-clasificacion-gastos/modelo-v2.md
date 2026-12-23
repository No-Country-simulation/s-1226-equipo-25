# E2-4 - Modelo de clasificación de gastos V2

## 1. Objetivo

Modelo de Machine Learning para clasificar automáticamente gastos en 14 categorías.
Está preparado para integrarse con Backend y procesar varias transacciones por solicitud.

## 2. Entrada esperada

El contrato recibe una lista de transacciones con descripcion y valor.
El modelo utiliza solamente descripcion. El campo valor se recibe, pero no participa en la predicción.

La decisión de no utilizar valor se tomó después de comparar experimentalmente ambas variantes.

## 3. Dataset

| Origen | Registros |
|---|---:|
| Dataset original | 196.750 |
| Datos sintéticos agregados | 10.800 |
| Total | 207.550 |

Los datos sintéticos amplían la variedad de descripciones en categorías con poca diversidad.
No representan transacciones reales observadas.

## 4. Preparación de datos

- Se conservaron gastos aprobados.
- Se descartaron registros sin descripción, importe o categoría.
- Se normalizaron las descripciones: minúsculas, eliminación de tildes y espacios redundantes.
- Se verificó que no hubiera descripciones normalizadas asociadas a categorías contradictorias.
- La separación de entrenamiento y prueba se realizó por descripción normalizada.
- No hubo descripciones compartidas entre ambos conjuntos.

| Conjunto | Registros | Descripciones |
|---|---:|---:|
| Entrenamiento | 136.038 | 179 |
| Prueba | 71.512 | 52 |

## 5. Arquitectura

Pipeline compuesto por TF-IDF de caracteres y Regresión Logística.

- Analizador TF-IDF: char_wb
- N-gramas: 3 a 5 caracteres
- Máximo de características: 10.000
- sublinear_tf: True
- class_weight: balanced
- max_iter: 2000
- random_state: 42

La normalización está integrada en el vectorizador mediante normalizacion_v2.py.

## 6. Resultados de evaluación

| Métrica | Resultado |
|---|---:|
| Accuracy | 0.9808 |
| F1 Macro | 0.9819 |
| F1 Weighted | 0.9805 |

La evaluación se realizó sobre 52 descripciones no vistas durante el entrenamiento.

### Limitaciones

El conjunto de entrenamiento combina 196.750 registros originales y 10.800 registros sintéticos. La evaluación se realizó sobre 52 descripciones normalizadas no vistas durante el entrenamiento. Aunque los resultados obtenidos son elevados, el tamaño reducido del conjunto de prueba y la incorporación de datos sintéticos limitan la evidencia disponible sobre la capacidad de generalización a nuevas descripciones reales.

## 7. Integración con Backend
**Estado: propuesta técnica pendiente de revisión e integración por parte de Backend.**

### Archivos necesarios

- modelo_clasificador_gastos_v2.joblib
- normalizacion_v2.py

Ambos archivos deben estar disponibles en el entorno. El módulo de normalización debe estar en el Python import path antes de cargar el modelo.

### Dependencias

- Python
- scikit-learn
- NumPy
- SciPy
- joblib

Se recomienda utilizar versiones compatibles con las utilizadas durante el entrenamiento.

### Ejemplo de integración

```python
import joblib
import numpy as np
import normalizacion_v2

paquete = joblib.load("modelo_clasificador_gastos_v2.joblib")
modelo = paquete["modelo"]

def clasificar_transacciones(transacciones):
    descripciones = [item["descripcion"] for item in transacciones]
    categorias = modelo.predict(descripciones)
    probabilidades = modelo.predict_proba(descripciones)
    return [
        {
            "categoria": str(categorias[i]),
            "confianza": float(np.max(probabilidades[i]))
        }
        for i in range(len(categorias))
    ]
```

Backend debe validar que la lista no esté vacía y que cada descripción sea un texto válido.

### Respuesta sugerida

```json
{
  "resultados": [
    {
      "categoria": "Alimentación",
      "confianza": 0.9286
    }
  ]
}
```

La estructura definitiva de respuesta debe coordinarse con Backend.

## 8. Interpretación de la confianza

La confianza corresponde a la probabilidad máxima devuelta por predict_proba.
Las probabilidades no fueron calibradas y no representan garantías de acierto.
Los umbrales de revisión manual deberán definirse y validarse por separado.

## 9. Artefactos

| Archivo | Descripción |
|---|---|
| modelo_clasificador_gastos_v2.joblib | Modelo y metadatos |
| normalizacion_v2.py | Función de normalización |
| documentacion_modelo_v2.md | Documentación técnica |

## 10. Versionado

- V1 se conserva sin modificaciones.
- V2 es independiente y acepta descripciones originales.
- No sobrescribir V1 al integrar o actualizar V2.

Proyecto: Finance AI - Asistente Inteligente de Salud Financiera
Responsable: Data Science
Fecha: 2026-12-23

### Diferencia respecto del dataset utilizado en V1

El dataset de V1 contenía 196.972 gastos aprobados. Para construir el dataset de V2 se aplicaron controles de disponibilidad de las variables necesarias para el entrenamiento.

La auditoría identificó 222 registros sin descripción (`descripcion_original` nula), equivalentes al 0,1127 % del conjunto inicial.

No se encontraron valores faltantes en los importes (`monto`) ni en las categorías (`categoria`).

Dado que V2 utiliza exclusivamente el texto de la descripción como variable predictora, los registros sin descripción fueron excluidos por no disponer de la información necesaria para la clasificación.

El dataset final de V2 quedó conformado por 196.750 registros originales, antes de incorporar los datos sintéticos.

Esta diferencia responde a un criterio explícito de disponibilidad de datos y no a una reducción arbitraria del conjunto.
