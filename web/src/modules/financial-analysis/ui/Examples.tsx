"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useFormContext } from "react-hook-form";
import { FondoDegradado } from "@/shared/ui/GradientBackground";
import { Encabezado } from "@/shared/ui/Header";
import { Icono } from "@/shared/ui/Icon";
import { claseBotonPrimario, claseFoco } from "@/shared/ui/styles";
import { useAnalisis } from "../hooks/AnalysisProvider";
import {
  calcularPorcentajeDeuda,
  formatearPorcentajeDeuda,
} from "../model/debt";
import { EJEMPLOS } from "../model/example";
import type { DatosAnalisis } from "../model/financial-analysis.schema";
import { InsigniaPerfil } from "./ProfileBadge";

export function Ejemplos() {
  const router = useRouter();
  const { reset } = useFormContext<DatosAnalisis>();
  const { analizar, reiniciar } = useAnalisis();

  function verEjemplo(datos: DatosAnalisis) {
    reset(datos, { keepDefaultValues: true });
    analizar(datos, true);
    router.push("/analysis/results");
  }

  function cargarMisDatos() {
    // Si antes se abrió un ejemplo, sus datos no quedan en el formulario
    reset();
    reiniciar();
  }

  return (
    <div className="relative isolate flex min-h-dvh flex-col">
      <FondoDegradado variante="bienvenida" />
      <Encabezado volverA="/">
        <span className="text-sm text-neutral-600">Ejemplos</span>
      </Encabezado>
      <main className="contenedor flex flex-col gap-8 pt-4 pb-12 lg:items-center lg:gap-10 lg:pt-40 lg:pb-50">
        <div className="flex flex-col gap-4 entrada-0 lg:items-center lg:pb-18 lg:text-center">
          <h1 className="titulo-pantalla">¿A cuál te pareces más?</h1>
          <p className="leading-5">
            Mira un resultado con datos de ejemplo. No hace falta cargar nada.
          </p>
        </div>
        <ul className="grid w-full gap-2 entrada-1 lg:max-w-273 lg:grid-cols-3">
          {EJEMPLOS.map(({ nombre, perfil, datos }) => (
            // En desktop, Saludable va al final
            <li
              key={nombre}
              className={perfil === "Saludable" ? "lg:order-last" : ""}
            >
              <button
                type="button"
                onClick={() => verEjemplo(datos)}
                className={`flex w-full flex-col gap-4 rounded-card bg-neutral-0 p-5 text-left transition-colors hover:bg-neutral-50 lg:min-h-52 ${claseFoco}`}
              >
                <InsigniaPerfil perfil={perfil} />
                <span className="titulo-seccion lg:text-[2.5rem]">
                  {nombre}
                </span>
                <span className="mt-auto flex w-full items-center justify-between gap-4 lg:text-destacado">
                  Deudas:{" "}
                  {formatearPorcentajeDeuda(
                    calcularPorcentajeDeuda(
                      datos.monto_deuda,
                      datos.ingreso_mensual,
                    ),
                  )}{" "}
                  del ingreso
                  <Icono nombre="flecha" className="size-4.5" />
                </span>
              </button>
            </li>
          ))}
        </ul>
        <Link
          href="/analysis/data"
          onClick={cargarMisDatos}
          className={`${claseBotonPrimario} w-full entrada-2 lg:max-w-110`}
        >
          Mejor cargo mis datos
          <Icono nombre="flecha" />
        </Link>
      </main>
    </div>
  );
}
