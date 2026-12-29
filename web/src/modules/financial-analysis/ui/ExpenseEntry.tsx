"use client";

import { Controller, type UseFormReturn } from "react-hook-form";
import { CampoMonto } from "@/shared/ui/AmountInput";
import { ErrorCampo } from "@/shared/ui/FieldError";
import { Icono } from "@/shared/ui/Icon";
import { claseCampo, claseFoco } from "@/shared/ui/styles";
import type { Transaccion } from "../model/financial-analysis.schema";

interface CargaGastoProps {
  formulario: UseFormReturn<Transaccion>;
  alAgregar: (gasto: Transaccion) => void;
}

export function CargaGasto({ formulario, alAgregar }: CargaGastoProps) {
  const {
    control,
    register,
    handleSubmit,
    formState: { errors },
  } = formulario;

  return (
    <form
      noValidate
      onSubmit={handleSubmit(alAgregar)}
      className="flex flex-col gap-2"
    >
      <div className="grid grid-cols-[minmax(0,1.13fr)_minmax(0,1fr)_56px] items-end gap-1 lg:grid-cols-[156px_minmax(0,1fr)_56px]">
        <div className="flex flex-col gap-2">
          <label htmlFor="gasto-descripcion" className="whitespace-nowrap">
            ¿En qué gastaste?
          </label>
          <input
            id="gasto-descripcion"
            type="text"
            autoComplete="off"
            placeholder="Ej.: Farmacia"
            aria-invalid={Boolean(errors.descripcion)}
            aria-describedby="gasto-error"
            className={claseCampo}
            {...register("descripcion")}
          />
        </div>
        <div className="flex flex-col gap-2">
          <label htmlFor="gasto-valor">¿Cuánto?</label>
          <Controller
            control={control}
            name="valor"
            render={({ field: { value, onChange, ...campo } }) => (
              <CampoMonto
                {...campo}
                id="gasto-valor"
                valor={value}
                alCambiar={onChange}
                aria-invalid={Boolean(errors.valor)}
                aria-describedby="gasto-error"
              />
            )}
          />
        </div>
        <button
          type="submit"
          aria-label="Agregar gasto"
          className={`mb-px flex size-14 items-center justify-center rounded-pill bg-neutral-950 text-neutral-0 transition-colors hover:bg-neutral-800 active:bg-neutral-1000 ${claseFoco}`}
        >
          <Icono nombre="mas" />
        </button>
      </div>
      <ErrorCampo
        id="gasto-error"
        mensaje={
          errors.root?.message ??
          errors.descripcion?.message ??
          errors.valor?.message
        }
      />
    </form>
  );
}
