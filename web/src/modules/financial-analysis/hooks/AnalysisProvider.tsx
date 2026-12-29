"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { createContext, type ReactNode, useContext } from "react";
import { FormProvider, useForm } from "react-hook-form";
import {
  type DatosAnalisis,
  datosAnalisisSchema,
} from "../model/financial-analysis.schema";
import { useAnalisisFinanciero } from "./useFinancialAnalysis";

const ContextoAnalisis = createContext<ReturnType<
  typeof useAnalisisFinanciero
> | null>(null);

export function ProveedorAnalisis({ children }: { children: ReactNode }) {
  const analisis = useAnalisisFinanciero();
  const formulario = useForm<DatosAnalisis>({
    resolver: zodResolver(datosAnalisisSchema),
    mode: "all",
    defaultValues: {
      ingreso_mensual: Number.NaN,
      monto_deuda: Number.NaN,
      transacciones: [],
    },
  });

  return (
    <ContextoAnalisis value={analisis}>
      <FormProvider {...formulario}>{children}</FormProvider>
    </ContextoAnalisis>
  );
}

export function useAnalisis() {
  const contexto = useContext(ContextoAnalisis);
  if (!contexto) {
    throw new Error("useAnalisis debe usarse dentro de ProveedorAnalisis");
  }
  return contexto;
}
