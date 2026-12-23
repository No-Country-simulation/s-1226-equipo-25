# Data Science — Finance AI

## Propósito

Esta carpeta reúne los entregables y aportes del área de Data Science para el proyecto Finance AI (FA-24).

El trabajo comprende el análisis exploratorio de datos (EDA), la preparación y validación de datasets, el desarrollo de modelos de clasificación de gastos y la evaluación de reglas de negocio para la determinación de perfiles financieros.

El objetivo es aportar soluciones basadas en datos, documentadas y reproducibles, facilitando su revisión por parte del equipo y su posterior integración con Backend.

## Organización

    data-science/
    ├── README.md
    ├── notebooks/
    ├── reports/
    │   ├── eda/
    │   ├── e2-4-clasificacion-gastos/
    │   └── e2-5-validacion-perfiles/
    └── src/

## Entregables

### EDA — Análisis exploratorio y preparación de datos

Ubicación: `reports/eda/documentacion_eda.md`

Incluye:
- Análisis exploratorio de usuarios y transacciones.
- Auditoría y limpieza de datos.
- Normalización de variables.
- Feature engineering.
- Construcción de datasets analíticos.
- Criterios de tratamiento de datos faltantes y limitaciones.

### E2-4 — Clasificación de gastos

Ubicación: `reports/e2-4-clasificacion-gastos/`

**V1 — Random Forest**
- Clasificación de gastos en 14 categorías.
- Evaluación con partición estratificada y separación por usuario.
- Métricas globales y por categoría.
- Análisis de limitaciones y generalización.

**V2 — TF-IDF + Logistic Regression**
- Clasificación basada en descripciones de transacciones.
- Normalización textual y extracción de características mediante TF-IDF.
- Evaluación con separación por descripciones normalizadas.
- Artefactos y documentación preparados para evaluar su integración.

Los resultados de ambas versiones corresponden a experimentos diferentes y utilizan criterios de preparación y evaluación distintos.

### E2-5 — Validación de perfiles financieros (RN-003)

Ubicación: `reports/e2-5-validacion-perfiles/validacion-rn-003.md`

Incluye:
- Validación de los indicadores de endeudamiento, ahorro y gastos sobre ingresos.
- Evaluación de umbrales y casos límite.
- Distribución de perfiles Saludable, En observación y En riesgo.
- Auditoría de recuperación de fechas.
- Comparación del impacto de los datos completados sobre los perfiles.

**Decisión de arquitectura:** el perfil se determina mediante reglas de negocio en Backend. No se desarrolla un modelo de Machine Learning para predecir perfiles.

## Criterios de trabajo

- Preservar los datasets originales.
- Trabajar sobre copias controladas.
- Documentar transformaciones y decisiones metodológicas.
- Evitar la filtración de información entre entrenamiento y evaluación.
- Evaluar métricas globales y por categoría.
- Registrar limitaciones y supuestos.
- No versionar información financiera sensible ni datasets originales.

## Integración y coordinación

Los modelos y resultados desarrollados por Data Science deben coordinarse con Backend para definir contratos de entrada y salida, dependencias, almacenamiento de artefactos e integración en los servicios existentes.

La documentación de una entrega no implica que su integración en la aplicación esté implementada o aprobada.

Las reglas de negocio deben mantenerse alineadas con las definiciones acordadas por el equipo.

## Estado de los entregables

- EDA: documentación preparada.
- E2-4 V1: modelo y evaluación documentados.
- E2-4 V2: modelo, evaluación y artefactos documentados.
- E2-5: validación técnica documentada; pendiente confirmar con el equipo la unidad de registro aplicable al umbral del 10 % de datos completados.

---

**Responsable de los entregables:** Data Science.
