import type { ClienteAnalisisFinanciero } from "./financial-analysis.client";
import { clienteHttpAnalisisFinanciero } from "./http-financial-analysis.client";
import { clienteMockAnalisisFinanciero } from "./mock-financial-analysis.client";

// Mocks activos por defecto
const usarMocks = process.env.NEXT_PUBLIC_USE_MOCKS !== "false";

export const clienteAnalisisFinanciero: ClienteAnalisisFinanciero = usarMocks
  ? clienteMockAnalisisFinanciero
  : clienteHttpAnalisisFinanciero;

export type { ClienteAnalisisFinanciero };
