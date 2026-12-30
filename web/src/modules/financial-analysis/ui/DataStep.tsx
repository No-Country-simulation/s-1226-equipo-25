"use client";

import { useRouter } from "next/navigation";
import { type SubmitEvent, useState } from "react";
import { Controller, useFormContext, useWatch } from "react-hook-form";
import { CampoMonto } from "@/shared/ui/AmountInput";
import { ErrorCampo } from "@/shared/ui/FieldError";
import { Icono } from "@/shared/ui/Icon";
import { claseBotonPrimario } from "@/shared/ui/styles";
import {
  type DatosAnalisis,
  FRECUENCIAS_AHORRO,
} from "../model/financial-analysis.schema";
import { INFO_AHORRO } from "../model/savings";
import { NivelDeuda } from "./DebtLevel";
import { EstructuraPaso } from "./StepLayout";

const CAMPOS = [
  { nombre: "ingreso_mensual", descripcion: "cuánto ganas" },
  { nombre: "monto_deuda", descripcion: "cuánto pagas de deudas" },
  { nombre: "frecuencia_ahorro", descripcion: "cada cuánto ahorras" },
] as const;

const formatoLista = new Intl.ListFormat("es", { type: "conjunction" });

export function PasoDatos() {
  const router = useRouter();
  const [intentoSeguir, setIntentoSeguir] = useState(false);
  const {
    control,
    register,
    trigger,
    formState: { errors },
  } = useFormContext<DatosAnalisis>();
  const [ingreso, deuda] = useWatch({
    control,
    name: ["ingreso_mensual", "monto_deuda"],
  });

  const faltantes = CAMPOS.filter(({ nombre }) => errors[nombre]);

  async function continuar(evento: SubmitEvent<HTMLFormElement>) {
    evento.preventDefault();
    const valido = await trigger(
      CAMPOS.map(({ nombre }) => nombre),
      { shouldFocus: true },
    );
    setIntentoSeguir(!valido);
    if (valido) router.push("/analysis/expenses");
  }

  return (
    <EstructuraPaso
      paso={1}
      volverA="/"
      titulo="Tus datos del mes"
      ayuda="Usa números aproximados."
      ayudaDesktop="No guardamos estos datos: se usan solo para este análisis."
    >
      <form noValidate onSubmit={continuar} className="flex flex-col gap-8">
        {intentoSeguir && faltantes.length > 0 && (
          <div
            role="alert"
            className="flex flex-col gap-1.5 rounded-notice bg-risk-100/60 p-4 leading-5 text-risk-on-gradient"
          >
            <p className="font-semibold">
              Revisa {faltantes.length}{" "}
              {faltantes.length === 1 ? "dato" : "datos"} para seguir
            </p>
            <p>
              Falta completar{" "}
              {formatoLista.format(
                faltantes.map(({ descripcion }) => descripcion),
              )}
              .
            </p>
          </div>
        )}

        <div className="flex flex-col gap-2">
          <label htmlFor="ingreso_mensual">¿Cuánto ganas por mes?</label>
          <Controller
            control={control}
            name="ingreso_mensual"
            render={({ field: { value, onChange, ...campo } }) => (
              <CampoMonto
                {...campo}
                id="ingreso_mensual"
                valor={value}
                alCambiar={onChange}
                placeholder="0"
                aria-invalid={Boolean(errors.ingreso_mensual)}
                aria-describedby="ingreso_mensual-ayuda"
              />
            )}
          />
          <div id="ingreso_mensual-ayuda">
            {errors.ingreso_mensual ? (
              <ErrorCampo mensaje={errors.ingreso_mensual.message} />
            ) : (
              <p className="text-ayuda text-neutral-600">
                En pesos, ya descontados los impuestos.
              </p>
            )}
          </div>
        </div>

        <div className="flex flex-col gap-2">
          <label htmlFor="monto_deuda">¿Cuánto pagas de deudas por mes?</label>
          <Controller
            control={control}
            name="monto_deuda"
            render={({ field: { value, onChange, ...campo } }) => (
              <CampoMonto
                {...campo}
                id="monto_deuda"
                valor={value}
                alCambiar={onChange}
                placeholder="0"
                aria-invalid={Boolean(errors.monto_deuda)}
                aria-describedby="monto_deuda-ayuda"
              />
            )}
          />
          <div id="monto_deuda-ayuda">
            {errors.monto_deuda ? (
              <ErrorCampo mensaje={errors.monto_deuda.message} />
            ) : (
              <p className="text-ayuda text-neutral-600">
                Cuotas de tarjetas y préstamos. Si no tienes, pon 0.
              </p>
            )}
          </div>
        </div>

        <NivelDeuda monto={deuda} ingreso={ingreso} />

        <fieldset
          aria-describedby="frecuencia_ahorro-error"
          className="flex flex-col gap-2"
        >
          <legend className="mb-3 font-medium">¿Cada cuánto ahorras?</legend>
          <div className="flex gap-1">
            {FRECUENCIAS_AHORRO.map((frecuencia) => (
              <label
                key={frecuencia}
                className="flex min-h-13 flex-auto cursor-pointer items-center justify-center rounded-pill border border-transparent bg-neutral-50 px-2 transition-colors hover:bg-neutral-100 has-checked:border-neutral-950 has-checked:bg-seleccion has-focus-visible:outline-2 has-focus-visible:outline-offset-2 has-focus-visible:outline-neutral-950 lg:flex-1"
              >
                <input
                  type="radio"
                  value={frecuencia}
                  className="sr-only"
                  {...register("frecuencia_ahorro")}
                />
                {INFO_AHORRO[frecuencia].nombre}
              </label>
            ))}
          </div>
          <ErrorCampo
            id="frecuencia_ahorro-error"
            mensaje={errors.frecuencia_ahorro?.message}
          />
        </fieldset>

        <button type="submit" className={`${claseBotonPrimario} mt-6 w-full`}>
          Seguir
          <Icono nombre="flecha" />
        </button>
      </form>
    </EstructuraPaso>
  );
}
