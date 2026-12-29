import type { ErrorResponse } from "../model/financial-analysis.types";
import type { ClienteAnalisisFinanciero } from "./financial-analysis.client";

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:4000";

async function enviar<Respuesta>(
  ruta: string,
  cuerpo: unknown,
  mensajeError: string,
) {
  const respuesta = await fetch(`${API_URL}${ruta}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(cuerpo),
  });

  if (!respuesta.ok) {
    const error = (await respuesta
      .json()
      .catch(() => null)) as ErrorResponse | null;
    throw new Error(error?.mensaje ?? mensajeError);
  }

  return (await respuesta.json()) as Respuesta;
}

export const clienteHttpAnalisisFinanciero: ClienteAnalisisFinanciero = {
  analizar: (solicitud) =>
    enviar(
      "/analisis-financiero",
      solicitud,
      "No se pudo realizar el análisis financiero",
    ),
  clasificar: (transacciones) =>
    enviar(
      "/clasificacion-transacciones",
      { transacciones },
      "No se pudieron clasificar los gastos",
    ),
};
