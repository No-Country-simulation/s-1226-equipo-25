# Ejemplos de análisis: SALUDABLE vs EN_OBSERVACION vs EN_RIESGO

Tres casos del endpoint `POST /resumen-analisis-ia` para ver cómo viajan los datos y por qué
cada uno cae en un perfil distinto.

**Quién calcula qué:**

- **Reglas** (siempre iguales): `indicadores`, puntos, `perfil_financiero` y `probabilidad`.
- **IA (OpenRouter)**: las categorías de `resumen_gastos` y las `recomendaciones`.

Por eso, en las respuestas de abajo, indicadores, perfil y probabilidad son exactos, pero las
categorías y recomendaciones son **ilustrativas**: la IA las redacta y pueden variar en cada request.

## Flujo de datos

```
Backend ──(request JSON)──▶ IA: POST /resumen-analisis-ia ──(response JSON)──▶ Backend
```

**Lo que envía el backend (request):**

| Campo                 | Tipo                            | Reglas                                       |
| --------------------- | ------------------------------- | -------------------------------------------- |
| `ingreso_mensual`     | number                          | obligatorio, > 0                             |
| `nivel_endeudamiento` | number                          | obligatorio, 0 – 100 (% del ingreso)         |
| `frecuencia_ahorro`   | string                          | `ALTA`, `MEDIA` o `BAJA` (acepta minúsculas) |
| `transacciones`       | array de `{descripcion, valor}` | opcional; `valor` >= 0                       |

**Lo que devuelve la IA (response):**

| Campo               | Qué es                                                                  |
| ------------------- | ----------------------------------------------------------------------- |
| `indicadores`       | ingreso, total gastado, endeudamiento y `porcentaje_gasto` calculado    |
| `perfil_financiero` | `SALUDABLE`, `EN_OBSERVACION` o `EN_RIESGO`                             |
| `probabilidad`      | confianza en el perfil (0.6 = caso dudoso, 1.0 = caso muy claro)        |
| `recomendaciones`   | consejos de la IA según los factores con menos puntos                   |
| `resumen_gastos`    | total por categoría; la IA nombra las categorías (no son fijas)         |
| `fuente`            | `"ia"` o `"respaldo"` (la IA no respondió, ver al final)                |

## Cómo se decide el perfil

Se suman puntos de tres factores (máx. 6):

| Factor              | 2 pts | 1 pt   | 0 pts |
| ------------------- | ----- | ------ | ----- |
| Frecuencia ahorro   | ALTA  | MEDIA  | BAJA  |
| Endeudamiento       | < 30% | 30–50% | > 50% |
| % gasto del ingreso | < 50% | 50–80% | > 80% |

**5–6 pts → SALUDABLE · 3–4 pts → EN_OBSERVACION · 0–2 pts → EN_RIESGO**

## Comparación rápida

|                    | SALUDABLE              | EN_OBSERVACION        | EN_RIESGO              |
| ------------------ | ---------------------- | --------------------- | ---------------------- |
| Ingreso            | 3000                   | 2000                  | 1500                   |
| Endeudamiento      | 15% → **2 pts**        | 35% → **1 pt**        | 60% → **0 pts**        |
| Ahorro             | ALTA → **2 pts**       | MEDIA → **1 pt**      | BAJA → **0 pts**       |
| Gastos             | 1200 = 40% → **2 pts** | 1400 = 70% → **1 pt** | 1350 = 90% → **0 pts** |
| **Total**          | **6 pts**              | **3 pts**             | **0 pts**              |
| Probabilidad       | 1.0                    | 0.6                   | 1.0                    |

---

## 1. SALUDABLE

Ingreso alto respecto a sus gastos, poca deuda y ahorra con frecuencia.

**Request (backend → IA)**

```json
{
  "ingreso_mensual": 3000,
  "nivel_endeudamiento": 15,
  "frecuencia_ahorro": "ALTA",
  "transacciones": [
    { "descripcion": "Arriendo departamento", "valor": 700 },
    { "descripcion": "Supermercado semanal", "valor": 300 },
    { "descripcion": "Metro mensual", "valor": 60 },
    { "descripcion": "Netflix", "valor": 15 },
    { "descripcion": "Curso de ingles", "valor": 125 }
  ]
}
```

**Response (IA → backend)**

```json
{
  "indicadores": {
    "ingreso_mensual": 3000.0,
    "total_gastos": 1200.0,
    "nivel_endeudamiento": 15.0,
    "porcentaje_gasto": 40.0
  },
  "perfil_financiero": "SALUDABLE",
  "probabilidad": 1.0,
  "recomendaciones": [
    "Tienes un excedente de 1800 al mes: destina una parte a un fondo de emergencia de 3 a 6 meses.",
    "Con tu deuda en 15%, puedes empezar a invertir de forma periódica el dinero que ya ahorras."
  ],
  "resumen_gastos": {
    "Vivienda": 700.0,
    "Alimentación": 300.0,
    "Transporte": 60.0,
    "Entretenimiento": 15.0,
    "Educación": 125.0
  },
  "fuente": "ia"
}
```

**Por qué:** 2 + 2 + 2 = 6 puntos, el máximo, por eso la probabilidad es 1.0. Como no falla en
ningún factor, la IA se enfoca en qué hacer con el excedente.

---

## 2. EN_OBSERVACION

Está bien pero en el límite: deuda moderada, ahorra a veces y gasta gran parte del ingreso.

**Request (backend → IA)**

```json
{
  "ingreso_mensual": 2000,
  "nivel_endeudamiento": 35,
  "frecuencia_ahorro": "media",
  "transacciones": [
    { "descripcion": "Alquiler", "valor": 650 },
    { "descripcion": "Restaurante con amigos", "valor": 280 },
    { "descripcion": "Supermercado", "valor": 220 },
    { "descripcion": "Uber", "valor": 120 },
    { "descripcion": "Spotify", "valor": 10 },
    { "descripcion": "Regalo cumpleanos", "valor": 120 }
  ]
}
```

> `"media"` en minúsculas es válido: la API lo normaliza a `MEDIA`.

**Response (IA → backend)**

```json
{
  "indicadores": {
    "ingreso_mensual": 2000.0,
    "total_gastos": 1400.0,
    "nivel_endeudamiento": 35.0,
    "porcentaje_gasto": 70.0
  },
  "perfil_financiero": "EN_OBSERVACION",
  "probabilidad": 0.6,
  "recomendaciones": [
    "Tu deuda está en 35%: intenta bajarla a menos de 30% adelantando la cuota con mayor interés.",
    "Gastas 500 en Alimentación, 280 de ellos en restaurantes: reducirlos a la mitad libera 140 al mes.",
    "Automatiza un ahorro fijo del 10% (200) apenas recibas tu ingreso."
  ],
  "resumen_gastos": {
    "Vivienda": 650.0,
    "Alimentación": 500.0,
    "Transporte": 120.0,
    "Entretenimiento": 10.0,
    "Regalos": 120.0
  },
  "fuente": "ia"
}
```

**Por qué:** 1 + 1 + 1 = 3 puntos, justo el límite entre EN_RIESGO y EN_OBSERVACION, por eso
la probabilidad es la más baja (0.6). Fíjate que:

- La IA pone "Restaurante" y "Supermercado" en la misma categoría, **Alimentación**, y se suman (280 + 220 = 500).
- "Regalo cumpleanos" ya no cae en "Otros": la IA crea la categoría **Regalos**.

---

## 3. EN_RIESGO

Mucha deuda, no ahorra y gasta casi todo lo que gana.

**Request (backend → IA)**

```json
{
  "ingreso_mensual": 1500,
  "nivel_endeudamiento": 60,
  "frecuencia_ahorro": "BAJA",
  "transacciones": [
    { "descripcion": "Alquiler", "valor": 600 },
    { "descripcion": "Delivery de comida", "valor": 350 },
    { "descripcion": "Taxi", "valor": 180 },
    { "descripcion": "Cine y juego online", "valor": 120 },
    { "descripcion": "Farmacia", "valor": 100 }
  ]
}
```

**Response (IA → backend)**

```json
{
  "indicadores": {
    "ingreso_mensual": 1500.0,
    "total_gastos": 1350.0,
    "nivel_endeudamiento": 60.0,
    "porcentaje_gasto": 90.0
  },
  "perfil_financiero": "EN_RIESGO",
  "probabilidad": 1.0,
  "recomendaciones": [
    "El 60% de tu ingreso va a deudas: prioriza pagar la de mayor interés y no tomes créditos nuevos.",
    "Gastas 350 en delivery: cocinar en casa podría ahorrarte más de la mitad.",
    "Cambia parte de los 180 en taxi por transporte público.",
    "Empieza con un ahorro pequeño pero fijo, aunque sea 50 al mes."
  ],
  "resumen_gastos": {
    "Vivienda": 600.0,
    "Alimentación": 350.0,
    "Transporte": 180.0,
    "Entretenimiento": 120.0,
    "Salud": 100.0
  },
  "fuente": "ia"
}
```

**Por qué:** 0 + 0 + 0 = 0 puntos, el peor caso posible, por eso la probabilidad vuelve a ser
1.0 (está muy claro que está en riesgo). La IA recomienda sobre los tres factores, empezando por la deuda.

---

## Errores de validación (422)

Si el backend envía datos inválidos, la IA responde `422` y no hace el análisis. Ejemplos:

```json
{ "ingreso_mensual": 0, "nivel_endeudamiento": 20, "frecuencia_ahorro": "ALTA" }
```

→ `ingreso_mensual` debe ser mayor que 0.

```json
{
  "ingreso_mensual": 2000,
  "nivel_endeudamiento": 120,
  "frecuencia_ahorro": "SIEMPRE"
}
```

→ `nivel_endeudamiento` debe estar entre 0 y 100, y `frecuencia_ahorro` debe ser ALTA, MEDIA o BAJA.

## Respuesta de respaldo (la IA no respondió)

Si no hay `OPENROUTER_API_KEY`, OpenRouter tarda más de `OPENROUTER_TIMEOUT` segundos, responde
con error o devuelve algo inválido, el endpoint **igual responde 200**. Perfil, probabilidad e
indicadores salen exactos (son reglas), pero todos los gastos van a `"Otros"` y se devuelve una
recomendación genérica. Ejemplo con el request del caso EN_OBSERVACION:

```json
{
  "indicadores": {
    "ingreso_mensual": 2000.0,
    "total_gastos": 1400.0,
    "nivel_endeudamiento": 35.0,
    "porcentaje_gasto": 70.0
  },
  "perfil_financiero": "EN_OBSERVACION",
  "probabilidad": 0.6,
  "recomendaciones": [
    "No pudimos generar recomendaciones personalizadas en este momento. Revisa tus gastos del mes e intenta de nuevo más tarde."
  ],
  "resumen_gastos": {
    "Otros": 1400.0
  },
  "fuente": "respaldo"
}
```

El backend puede usar `fuente` para decidir qué mostrar (por ejemplo, ocultar el gráfico de
categorías cuando es `"respaldo"`).
