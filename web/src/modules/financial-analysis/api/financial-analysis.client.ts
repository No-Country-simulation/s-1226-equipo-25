import type {
  AnalisisFinancieroRequest,
  Transaccion,
} from "../model/financial-analysis.schema";
import type {
  AnalisisFinancieroResponse,
  ClasificacionTransaccionesResponse,
} from "../model/financial-analysis.types";

export interface ClienteAnalisisFinanciero {
  analizar(
    solicitud: AnalisisFinancieroRequest,
  ): Promise<AnalisisFinancieroResponse>;
  clasificar(
    transacciones: Transaccion[],
  ): Promise<ClasificacionTransaccionesResponse>;
}
