"use client";

import {
  type Control,
  type FieldErrors,
  type UseFormRegister,
  useFieldArray,
} from "react-hook-form";
import { ErrorCampo } from "@/shared/ui/FieldError";
import type { AnalisisFinancieroRequest } from "../model/financial-analysis.schema";
import { claseInput } from "./styles";

interface CampoTransaccionesProps {
  control: Control<AnalisisFinancieroRequest>;
  register: UseFormRegister<AnalisisFinancieroRequest>;
  errors: FieldErrors<AnalisisFinancieroRequest>;
}

export function CampoTransacciones({
  control,
  register,
  errors,
}: CampoTransaccionesProps) {
  const { fields, append, remove } = useFieldArray({
    control,
    name: "transacciones",
  });

  const errorLista =
    errors.transacciones?.message ?? errors.transacciones?.root?.message;

  return (
    <fieldset className="flex flex-col gap-3">
      <legend className="mb-2 text-sm font-medium text-foreground">
        Transacciones
      </legend>

      {fields.map((campo, indice) => {
        const erroresTransaccion = errors.transacciones?.[indice];
        const descripcionId = `transacciones-${indice}-descripcion`;
        const valorId = `transacciones-${indice}-valor`;

        return (
          <div key={campo.id} className="flex items-start gap-2">
            <div className="flex flex-1 flex-col gap-1">
              <label htmlFor={descripcionId} className="sr-only">
                Descripción de la transacción {indice + 1}
              </label>
              <input
                id={descripcionId}
                type="text"
                placeholder="Descripción (ej. Supermercado)"
                aria-invalid={Boolean(erroresTransaccion?.descripcion)}
                aria-describedby={`${descripcionId}-error`}
                className={claseInput}
                {...register(`transacciones.${indice}.descripcion`)}
              />
              <ErrorCampo
                id={`${descripcionId}-error`}
                mensaje={erroresTransaccion?.descripcion?.message}
              />
            </div>

            <div className="flex w-36 flex-col gap-1">
              <label htmlFor={valorId} className="sr-only">
                Valor de la transacción {indice + 1}
              </label>
              <input
                id={valorId}
                type="number"
                inputMode="decimal"
                step="0.01"
                min="0"
                placeholder="Valor"
                aria-invalid={Boolean(erroresTransaccion?.valor)}
                aria-describedby={`${valorId}-error`}
                className={claseInput}
                {...register(`transacciones.${indice}.valor`, {
                  valueAsNumber: true,
                })}
              />
              <ErrorCampo
                id={`${valorId}-error`}
                mensaje={erroresTransaccion?.valor?.message}
              />
            </div>

            <button
              type="button"
              onClick={() => remove(indice)}
              disabled={fields.length === 1}
              aria-label={`Eliminar transacción ${indice + 1}`}
              className="rounded-md border border-border px-3 py-2 text-muted hover:bg-hover disabled:cursor-not-allowed disabled:opacity-40"
            >
              ✕
            </button>
          </div>
        );
      })}

      <ErrorCampo mensaje={errorLista} />

      <button
        type="button"
        onClick={() => append({ descripcion: "", valor: Number.NaN })}
        className="self-start rounded-md border border-dashed border-border px-3 py-2 text-sm text-foreground hover:bg-hover"
      >
        + Agregar transacción
      </button>
    </fieldset>
  );
}
