import { formatearPorcentaje } from "@/shared/lib/format";
import {
  DEUDA_ATENCION_MAXIMA,
  DEUDA_SALUDABLE_MAXIMA,
  formatearPorcentajeDeuda,
} from "./debt";
import type { AnalisisFinancieroResponse } from "./financial-analysis.types";
import { INFO_AHORRO } from "./savings";

export const GASTO_SALUDABLE_MAXIMO = 70;

export type NivelIndicador = "bien" | "atencion" | "alto";

export interface Indicador {
  id: "gasto" | "deuda" | "ahorro";
  nombre: string;
  valor: string;
  nivel: NivelIndicador;
}

function definirNivelDeuda(porcentaje: number): NivelIndicador {
  if (porcentaje <= DEUDA_SALUDABLE_MAXIMA) return "bien";
  return porcentaje <= DEUDA_ATENCION_MAXIMA ? "atencion" : "alto";
}

export function calcularTotalGastos(transacciones: { valor: number }[]) {
  return transacciones.reduce(
    (total, { valor }) => total + (Number.isNaN(valor) ? 0 : valor),
    0,
  );
}

export function calcularIndicadores(
  {
    ingreso_mensual,
    total_gastos,
    nivel_endeudamiento,
    frecuencia_ahorro,
  }: AnalisisFinancieroResponse["indicadores"],
  porcentajeDeuda = Math.round(nivel_endeudamiento),
): Indicador[] {
  const porcentajeGasto = (total_gastos / ingreso_mensual) * 100;

  return [
    {
      id: "gasto",
      nombre: "Gastos sobre ingreso",
      valor: formatearPorcentaje(porcentajeGasto),
      nivel: porcentajeGasto <= GASTO_SALUDABLE_MAXIMO ? "bien" : "atencion",
    },
    {
      id: "deuda",
      nombre: "Deudas sobre ingreso",
      valor: formatearPorcentajeDeuda(porcentajeDeuda),
      nivel: definirNivelDeuda(porcentajeDeuda),
    },
    {
      id: "ahorro",
      nombre: "Frecuencia de ahorro",
      valor: INFO_AHORRO[frecuencia_ahorro].nombre,
      nivel: frecuencia_ahorro === "Baja" ? "atencion" : "bien",
    },
  ];
}
