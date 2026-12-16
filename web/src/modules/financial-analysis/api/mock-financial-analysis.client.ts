import type { AnalisisFinancieroRequest } from "../model/financial-analysis.schema";
import type { AnalisisFinancieroResponse } from "../model/financial-analysis.types";
import type { ClienteAnalisisFinanciero } from "./financial-analysis.client";

const DEMORA_MOCK_MS = 600;

// Ejemplo de respuesta del contrato
const RESPUESTA_MOCK: Omit<AnalisisFinancieroResponse, "indicadores"> = {
  perfil_financiero: "En observación",
  probabilidad: 0.82,
  resumen_gastos: {
    alimentacion: 420,
    transporte: 300,
    ocio: 40,
  },
  recomendaciones: [
    "Monitorear los gastos recurrentes de entretenimiento.",
    "Aumentar la reserva financiera mensual.",
  ],
};

export const clienteMockAnalisisFinanciero: ClienteAnalisisFinanciero = {
  async analizar(solicitud: AnalisisFinancieroRequest) {
    await new Promise((resolve) => setTimeout(resolve, DEMORA_MOCK_MS));

    const total_gastos = solicitud.transacciones.reduce(
      (total, transaccion) => total + transaccion.valor,
      0,
    );

    return {
      ...RESPUESTA_MOCK,
      indicadores: {
        ingreso_mensual: solicitud.ingreso_mensual,
        total_gastos,
        nivel_endeudamiento: solicitud.nivel_endeudamiento,
        frecuencia_ahorro: solicitud.frecuencia_ahorro,
      },
    };
  },
};
