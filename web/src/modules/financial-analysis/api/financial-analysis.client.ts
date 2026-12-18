import type { AnalisisFinancieroRequest } from "../model/financial-analysis.schema";
import type { AnalisisFinancieroResponse } from "../model/financial-analysis.types";

export interface ClienteAnalisisFinanciero {
  analizar(
    solicitud: AnalisisFinancieroRequest,
  ): Promise<AnalisisFinancieroResponse>;
}
