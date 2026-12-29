import type { Categoria } from "./categories";
import type {
  FrecuenciaAhorro,
  Transaccion,
} from "./financial-analysis.schema";

export type PerfilFinanciero = "Saludable" | "En observación" | "En riesgo";

export type Recomendacion = string | { etiqueta: string; texto: string };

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
  recomendaciones: Recomendacion[];
}

export interface TransaccionClasificada extends Transaccion {
  categoria: Categoria;
}

export interface ClasificacionTransaccionesResponse {
  transacciones_clasificadas: TransaccionClasificada[];
}

export interface ErrorResponse {
  error: string;
  mensaje: string;
  estado: number;
}
