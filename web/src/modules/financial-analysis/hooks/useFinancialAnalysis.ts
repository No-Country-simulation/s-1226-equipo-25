"use client";

import { useRef, useState } from "react";
import { clienteAnalisisFinanciero } from "../api";
import type { Categoria } from "../model/categories";
import {
  crearSolicitud,
  type DatosAnalisis,
} from "../model/financial-analysis.schema";
import type {
  AnalisisFinancieroResponse,
  TransaccionClasificada,
} from "../model/financial-analysis.types";

interface EstadoAnalisis {
  datos: DatosAnalisis | null;
  resultado: AnalisisFinancieroResponse | null;
  clasificadas: TransaccionClasificada[] | null;
  error: string | null;
  esEjemplo: boolean;
}

const ESTADO_INICIAL: EstadoAnalisis = {
  datos: null,
  resultado: null,
  clasificadas: null,
  error: null,
  esEjemplo: false,
};

export function useAnalisisFinanciero() {
  const [estado, setEstado] = useState(ESTADO_INICIAL);
  // Descarta las respuestas de un análisis que ya fue reemplazado
  const ultimoAnalisis = useRef(0);

  async function analizar(datos: DatosAnalisis, esEjemplo = false) {
    const id = ++ultimoAnalisis.current;
    const actualizar = (cambios: Partial<EstadoAnalisis>) => {
      if (id === ultimoAnalisis.current) {
        setEstado((previo) => ({ ...previo, ...cambios }));
      }
    };

    setEstado({ ...ESTADO_INICIAL, datos, esEjemplo });
    const solicitud = crearSolicitud(datos);

    const clasificacion = clienteAnalisisFinanciero
      .clasificar(solicitud.transacciones)
      .then((r) => actualizar({ clasificadas: r.transacciones_clasificadas }))
      .catch(() => {});

    try {
      const resultado = await clienteAnalisisFinanciero.analizar(solicitud);
      await clasificacion;
      actualizar({ resultado });
    } catch (e) {
      actualizar({
        error: e instanceof Error ? e.message : "Error inesperado",
      });
    }
  }

  function cambiarCategoria(indice: number, categoria: Categoria) {
    setEstado((previo) => ({
      ...previo,
      clasificadas:
        previo.clasificadas?.map((transaccion, i) =>
          i === indice ? { ...transaccion, categoria } : transaccion,
        ) ?? null,
    }));
  }

  function reiniciar() {
    ultimoAnalisis.current++;
    setEstado(ESTADO_INICIAL);
  }

  return { ...estado, analizar, cambiarCategoria, reiniciar };
}
