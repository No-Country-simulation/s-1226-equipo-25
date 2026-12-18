"use client";

import { useState } from "react";
import { clienteAnalisisFinanciero } from "../api";
import type { AnalisisFinancieroRequest } from "../model/financial-analysis.schema";
import type { AnalisisFinancieroResponse } from "../model/financial-analysis.types";

export function useAnalisisFinanciero() {
  const [solicitudEnviada, setSolicitudEnviada] =
    useState<AnalisisFinancieroRequest | null>(null);
  const [resultado, setResultado] = useState<AnalisisFinancieroResponse | null>(
    null,
  );
  const [error, setError] = useState<string | null>(null);

  async function analizar(solicitud: AnalisisFinancieroRequest) {
    setError(null);
    try {
      setResultado(await clienteAnalisisFinanciero.analizar(solicitud));
      setSolicitudEnviada(solicitud);
    } catch (e) {
      setResultado(null);
      setSolicitudEnviada(null);
      setError(e instanceof Error ? e.message : "Error inesperado");
    }
  }

  return { solicitudEnviada, resultado, error, analizar };
}
