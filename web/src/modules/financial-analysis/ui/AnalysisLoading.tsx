"use client";

import { useEffect, useState } from "react";
import { FondoDegradado } from "@/shared/ui/GradientBackground";
import { Encabezado } from "@/shared/ui/Header";
import { Icono } from "@/shared/ui/Icon";

const DEMORA_INDICADORES_MS = 1000;

interface AnalisisCargandoProps {
  cantidadGastos: number;
  gastosClasificados: boolean;
}

export function AnalisisCargando({
  cantidadGastos,
  gastosClasificados,
}: AnalisisCargandoProps) {
  const [indicadoresListos, setIndicadoresListos] = useState(false);

  useEffect(() => {
    if (!gastosClasificados) return;
    const temporizador = setTimeout(
      () => setIndicadoresListos(true),
      DEMORA_INDICADORES_MS,
    );
    return () => clearTimeout(temporizador);
  }, [gastosClasificados]);

  const pasos = [
    `Clasificamos ${cantidadGastos === 1 ? "tu gasto" : `tus ${cantidadGastos} gastos`}`,
    "Calculando tus indicadores",
    "Preparando tus recomendaciones",
  ];
  const pasoActual = gastosClasificados ? (indicadoresListos ? 2 : 1) : 0;

  return (
    <div className="relative isolate flex min-h-dvh flex-col">
      <FondoDegradado variante="analisis" animado />
      <Encabezado />
      <main className="contenedor flex flex-col items-center gap-10 pt-63 pb-12 text-center">
        <div className="flex flex-col gap-3">
          <h1 className="titulo-pantalla">Leyendo tus gastos</h1>
          <p className="text-neutral-600">Tarda unos segundos.</p>
        </div>
        <ol aria-live="polite" className="w-full max-w-73 text-left">
          {pasos.map((paso, indice) => (
            <li
              key={paso}
              aria-current={indice === pasoActual ? "step" : undefined}
              className={`flex min-h-12 items-center gap-3 border-t border-neutral-100 ${indice === pasoActual ? "font-semibold" : ""} ${indice > pasoActual ? "text-neutral-600" : ""}`}
            >
              <span className="flex size-4 shrink-0 items-center justify-center">
                {indice < pasoActual && (
                  <Icono nombre="tilde" className="size-4" />
                )}
                {indice === pasoActual && (
                  <span className="size-2 rounded-pill bg-sky-600" />
                )}
              </span>
              {paso}
            </li>
          ))}
        </ol>
      </main>
    </div>
  );
}
