import type { FrecuenciaAhorro } from "./financial-analysis.schema";

export type PerfilFinanciero = "Saludable" | "En observación" | "En riesgo";

export interface AnalisisFinancieroResponse {
  perfil_financiero: PerfilFinanciero;
  probabilidad: number;
  resumen_gastos: Record<string, number>;
  indicadores: {
    ingreso_mensual: number;
    total_gastos: number;
    nivel_endeudamiento: number;
    frecuencia_ahorro: FrecuenciaAhorro;
  };
  recomendaciones: string[];
}

export interface ErrorResponse {
  error: string;
  mensaje: string;
  estado: number;
}
