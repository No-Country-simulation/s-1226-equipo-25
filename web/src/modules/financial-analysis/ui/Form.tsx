"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { useForm, useWatch } from "react-hook-form";
import { ErrorCampo } from "@/shared/ui/FieldError";
import { useAnalisisFinanciero } from "../hooks/useFinancialAnalysis";
import {
  type AnalisisFinancieroRequest,
  analisisFinancieroRequestSchema,
  FRECUENCIAS_AHORRO,
} from "../model/financial-analysis.schema";
import { ResumenEnvio } from "./SubmissionSummary";
import { claseInput, claseLabel } from "./styles";
import { CampoTransacciones } from "./TransactionsFieldArray";

export function FormularioAnalisis() {
  const { solicitudEnviada, error, analizar } = useAnalisisFinanciero();

  const {
    control,
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<AnalisisFinancieroRequest>({
    resolver: zodResolver(analisisFinancieroRequestSchema),
    mode: "onTouched",
    defaultValues: {
      nivel_endeudamiento: 0,
      transacciones: [{ descripcion: "", valor: Number.NaN }],
    },
  });

  const nivelEndeudamiento = useWatch({
    control,
    name: "nivel_endeudamiento",
  });

  return (
    <div className="flex w-full flex-col gap-8">
      <form
        noValidate
        onSubmit={handleSubmit(analizar)}
        className="flex flex-col gap-6"
      >
        <div className="flex flex-col gap-2">
          <label htmlFor="ingreso_mensual" className={claseLabel}>
            Ingreso mensual
          </label>
          <input
            id="ingreso_mensual"
            type="number"
            inputMode="decimal"
            step="0.01"
            min="0"
            aria-invalid={Boolean(errors.ingreso_mensual)}
            aria-describedby="ingreso_mensual-error"
            className={claseInput}
            {...register("ingreso_mensual", { valueAsNumber: true })}
          />
          <ErrorCampo
            id="ingreso_mensual-error"
            mensaje={errors.ingreso_mensual?.message}
          />
        </div>

        <div className="flex flex-col gap-2">
          <label htmlFor="nivel_endeudamiento" className={claseLabel}>
            Nivel de endeudamiento:{" "}
            <output htmlFor="nivel_endeudamiento">
              {Number.isNaN(nivelEndeudamiento) ? 0 : nivelEndeudamiento}%
            </output>
          </label>
          <input
            id="nivel_endeudamiento"
            type="range"
            min={0}
            max={100}
            step={1}
            aria-invalid={Boolean(errors.nivel_endeudamiento)}
            aria-describedby="nivel_endeudamiento-error"
            className="accent-primary"
            {...register("nivel_endeudamiento", { valueAsNumber: true })}
          />
          <ErrorCampo
            id="nivel_endeudamiento-error"
            mensaje={errors.nivel_endeudamiento?.message}
          />
        </div>

        <div className="flex flex-col gap-2">
          <label htmlFor="frecuencia_ahorro" className={claseLabel}>
            Frecuencia de ahorro
          </label>
          <select
            id="frecuencia_ahorro"
            defaultValue=""
            aria-invalid={Boolean(errors.frecuencia_ahorro)}
            aria-describedby="frecuencia_ahorro-error"
            className={claseInput}
            {...register("frecuencia_ahorro")}
          >
            <option value="" disabled>
              Seleccioná una opción
            </option>
            {FRECUENCIAS_AHORRO.map((frecuencia) => (
              <option key={frecuencia} value={frecuencia}>
                {frecuencia}
              </option>
            ))}
          </select>
          <ErrorCampo
            id="frecuencia_ahorro-error"
            mensaje={errors.frecuencia_ahorro?.message}
          />
        </div>

        <CampoTransacciones
          control={control}
          register={register}
          errors={errors}
        />

        <button
          type="submit"
          disabled={isSubmitting}
          className="rounded-md bg-primary px-4 py-2 font-medium text-white hover:bg-primary-hover focus:outline-none focus:ring-2 focus:ring-primary focus:ring-offset-2 focus:ring-offset-surface disabled:opacity-60"
        >
          {isSubmitting ? "Enviando..." : "Enviar"}
        </button>
      </form>

      <ErrorCampo mensaje={error ?? undefined} />
      {solicitudEnviada && <ResumenEnvio solicitud={solicitudEnviada} />}
    </div>
  );
}
