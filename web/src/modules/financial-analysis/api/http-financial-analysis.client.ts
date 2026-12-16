import type { AnalisisFinancieroRequest } from "../model/financial-analysis.schema";
import type {
  AnalisisFinancieroResponse,
  ErrorResponse,
} from "../model/financial-analysis.types";
import type { ClienteAnalisisFinanciero } from "./financial-analysis.client";

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:4000";

export const clienteHttpAnalisisFinanciero: ClienteAnalisisFinanciero = {
  async analizar(solicitud: AnalisisFinancieroRequest) {
    const respuesta = await fetch(`${API_URL}/analisis-financiero`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(solicitud),
    });

    if (!respuesta.ok) {
      const cuerpo = (await respuesta
        .json()
        .catch(() => null)) as ErrorResponse | null;
      throw new Error(
        cuerpo?.mensaje ?? "No se pudo realizar el análisis financiero",
      );
    }

    return (await respuesta.json()) as AnalisisFinancieroResponse;
  },
};
