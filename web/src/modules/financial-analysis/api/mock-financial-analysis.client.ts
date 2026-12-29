import { formatearMonto } from "@/shared/lib/format";
import { type Categoria, sumarPorCategoria } from "../model/categories";
import { DEUDA_SALUDABLE_MAXIMA } from "../model/debt";
import type {
  AnalisisFinancieroRequest,
  Transaccion,
} from "../model/financial-analysis.schema";
import type {
  AnalisisFinancieroResponse,
  PerfilFinanciero,
  Recomendacion,
} from "../model/financial-analysis.types";
import { calcularIndicadores, calcularTotalGastos } from "../model/indicators";
import type { ClienteAnalisisFinanciero } from "./financial-analysis.client";

const DEMORA_CLASIFICACION_MS = 1000;
const DEMORA_ANALISIS_MS = 3000;

// Un gasto con esta descripción simula una falla del servicio
const DESCRIPCION_ERROR = "error";

const PALABRAS_CLAVE: [RegExp, Categoria][] = [
  [/super|comida|almac[eé]n|restaurante|delivery/i, "alimentacion"],
  [/alquiler|expensas|hipoteca/i, "vivienda"],
  [/transporte|combustible|nafta|taxi|uber|colectivo/i, "transporte"],
  [/\bluz\b|\bgas\b|\bagua\b|internet|tel[eé]fono/i, "servicios"],
  [/netflix|streaming|spotify|cine/i, "ocio"],
  [/m[eé]dic|farmacia|salud/i, "salud"],
  [/curso|colegio|universidad|libro/i, "educacion"],
];

function esperar(ms: number) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

function clasificarMock(transacciones: Transaccion[]) {
  return transacciones.map((transaccion) => ({
    ...transaccion,
    categoria:
      PALABRAS_CLAVE.find(([patron]) =>
        patron.test(transaccion.descripcion),
      )?.[1] ?? "otros",
  }));
}

function definirPerfil(
  indicadores: AnalisisFinancieroResponse["indicadores"],
): PerfilFinanciero {
  const { ingreso_mensual, total_gastos, nivel_endeudamiento } = indicadores;
  const alertas = calcularIndicadores(indicadores).filter(
    ({ nivel }) => nivel !== "bien",
  ).length;

  if (
    alertas > 1 ||
    total_gastos > ingreso_mensual ||
    nivel_endeudamiento >= 100
  ) {
    return "En riesgo";
  }
  return alertas === 1 ? "En observación" : "Saludable";
}

function definirProbabilidad(
  perfil: PerfilFinanciero,
  { otros = 0 }: Record<string, number>,
  total: number,
) {
  // Con muchos gastos sin clasificar, la confianza baja
  if (otros / total >= 0.3) return 0.61;
  return perfil === "Saludable" ? 0.88 : 0.82;
}

function recomendar(
  perfil: PerfilFinanciero,
  {
    ingreso_mensual,
    total_gastos,
    nivel_endeudamiento,
    frecuencia_ahorro,
  }: AnalisisFinancieroResponse["indicadores"],
  { ocio = 0, otros = 0 }: Record<string, number>,
) {
  const recomendaciones: Recomendacion[] = [];
  const agregar = (etiqueta: string, texto: string) =>
    recomendaciones.push({ etiqueta, texto });

  if (perfil === "Saludable") {
    agregar(
      "Ahorro",
      `Arma un fondo de emergencia de ${formatearMonto(total_gastos * 3)}: tres meses de tus gastos.`,
    );
    if (frecuencia_ahorro === "Alta") {
      agregar(
        "Ahorro",
        "Deja el ahorro en automático apenas cobras, como ya vienes haciendo.",
      );
    }
    if (ocio > 0) {
      agregar(
        "Ocio",
        `Tu Ocio (${formatearMonto(ocio)} al mes) está en un rango sano: no hace falta recortarlo.`,
      );
    }
    return recomendaciones;
  }

  const superaIngreso = total_gastos > ingreso_mensual;
  const cuotasSuperanIngreso = nivel_endeudamiento >= 100;

  if (cuotasSuperanIngreso) {
    agregar(
      "Deudas",
      "Habla con tu banco para bajar o unificar tus cuotas: es lo que más cambia tu mes.",
    );
  } else if (superaIngreso) {
    if (ocio + otros > 0) {
      agregar(
        "Ocio",
        "Elige un gasto de Ocio u Otros para pausar este mes: es el ajuste más rápido.",
      );
    }
    if (nivel_endeudamiento > DEUDA_SALUDABLE_MAXIMA) {
      agregar(
        "Deudas",
        "Si puedes, consulta en tu banco cómo reducir la cuota de tu tarjeta.",
      );
    }
  } else if (nivel_endeudamiento > DEUDA_SALUDABLE_MAXIMA) {
    const exceso =
      ((nivel_endeudamiento - DEUDA_SALUDABLE_MAXIMA) / 100) * ingreso_mensual;
    agregar(
      "Deudas",
      `Si bajas ${formatearMonto(exceso)} por mes en cuotas, tu endeudamiento pasa al ${DEUDA_SALUDABLE_MAXIMA}%.`,
    );
  }

  if (ocio > 0 && (cuotasSuperanIngreso || !superaIngreso)) {
    agregar(
      "Ocio",
      `Revisa tus suscripciones: hoy suman ${formatearMonto(ocio)} al mes.`,
    );
  }

  if (frecuencia_ahorro === "Baja" && cuotasSuperanIngreso) {
    agregar(
      "Ahorro",
      "Cuando bajen tus cuotas, separa un monto chico para empezar a ahorrar.",
    );
  } else if (frecuencia_ahorro === "Baja" && superaIngreso) {
    agregar(
      "Ahorro",
      "Cuando cobres, separa aunque sea un monto chico para empezar a ahorrar.",
    );
  } else if (frecuencia_ahorro !== "Alta") {
    agregar(
      "Ahorro",
      "Aparta un monto fijo apenas cobras para ahorrar todos los meses.",
    );
  }
  return recomendaciones;
}

export const clienteMockAnalisisFinanciero: ClienteAnalisisFinanciero = {
  async analizar(solicitud: AnalisisFinancieroRequest) {
    await esperar(DEMORA_ANALISIS_MS);
    if (
      solicitud.transacciones.some(
        ({ descripcion }) => descripcion.toLowerCase() === DESCRIPCION_ERROR,
      )
    ) {
      throw new Error("Error simulado");
    }

    const resumen_gastos = sumarPorCategoria(
      clasificarMock(solicitud.transacciones),
    );
    const indicadores = {
      ingreso_mensual: solicitud.ingreso_mensual,
      total_gastos: calcularTotalGastos(solicitud.transacciones),
      nivel_endeudamiento: solicitud.nivel_endeudamiento,
      frecuencia_ahorro: solicitud.frecuencia_ahorro,
    };
    const perfil_financiero = definirPerfil(indicadores);

    return {
      perfil_financiero,
      probabilidad: definirProbabilidad(
        perfil_financiero,
        resumen_gastos,
        indicadores.total_gastos,
      ),
      resumen_gastos,
      indicadores,
      recomendaciones: recomendar(
        perfil_financiero,
        indicadores,
        resumen_gastos,
      ),
    };
  },
  async clasificar(transacciones) {
    await esperar(DEMORA_CLASIFICACION_MS);
    return { transacciones_clasificadas: clasificarMock(transacciones) };
  },
};
