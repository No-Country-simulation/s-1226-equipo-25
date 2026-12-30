"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { useRouter } from "next/navigation";
import {
  type FieldErrors,
  useForm,
  useFormContext,
  useWatch,
} from "react-hook-form";
import { formatearMonto, formatearPorcentaje } from "@/shared/lib/format";
import { Icono } from "@/shared/ui/Icon";
import { BarraProgreso } from "@/shared/ui/ProgressBar";
import {
  claseBotonPrimario,
  claseEnlace,
  claseFoco,
  claseTarjeta,
} from "@/shared/ui/styles";
import { useAnalisis } from "../hooks/AnalysisProvider";
import { GASTOS_EJEMPLO } from "../model/example";
import {
  type DatosAnalisis,
  GASTOS_MAXIMOS,
  type Transaccion,
  transaccionSchema,
} from "../model/financial-analysis.schema";
import { calcularTotalGastos } from "../model/indicators";
import { CargaGasto } from "./ExpenseEntry";
import { EstructuraPaso } from "./StepLayout";

export function PasoGastos() {
  const router = useRouter();
  const { analizar } = useAnalisis();
  const { control, getValues, handleSubmit, setValue } =
    useFormContext<DatosAnalisis>();
  const [ingreso, gastos] = useWatch({
    control,
    name: ["ingreso_mensual", "transacciones"],
  });
  const entrada = useForm<Transaccion>({
    resolver: zodResolver(transaccionSchema),
    defaultValues: { descripcion: "", valor: Number.NaN },
  });

  const total = calcularTotalGastos(gastos);

  function agregarGasto(gasto: Transaccion) {
    const actuales = getValues("transacciones");
    if (actuales.length >= GASTOS_MAXIMOS) {
      entrada.setError("root", {
        message: `Puedes cargar hasta ${GASTOS_MAXIMOS} gastos`,
      });
      return false;
    }
    setValue("transacciones", [...actuales, gasto]);
    entrada.reset(undefined, { keepFieldsRef: true });
    entrada.setFocus("descripcion");
    return true;
  }

  function quitarGasto(indice: number) {
    setValue(
      "transacciones",
      gastos.filter((_, i) => i !== indice),
    );
  }

  function enviar(datos: DatosAnalisis) {
    analizar(datos);
    router.push("/analysis/results");
  }

  function manejarErrores(errores: FieldErrors<DatosAnalisis>) {
    if (
      errores.ingreso_mensual ||
      errores.monto_deuda ||
      errores.frecuencia_ahorro
    ) {
      router.push("/analysis/data");
    }
  }

  async function verResultado() {
    const { descripcion, valor } = entrada.getValues();
    if (descripcion.trim() || !Number.isNaN(valor)) {
      let agregado = false;
      await entrada.handleSubmit((gasto) => {
        agregado = agregarGasto(gasto);
      })();
      if (!agregado) return;
    }
    await handleSubmit(enviar, manejarErrores)();
  }

  return (
    <EstructuraPaso
      paso={2}
      volverA="/analysis/data"
      titulo="Tus gastos del mes"
      ayuda="Con 5 o más, el resultado es más preciso."
      ayudaDesktop="No hace falta que los montos sean exactos."
      pie={
        gastos.length > 0 && (
          <div className="flex flex-col gap-10 lg:gap-8">
            <div className="flex flex-col gap-2 text-sm font-medium text-neutral-600">
              <p className="flex items-baseline justify-between gap-4">
                {gastos.length} {gastos.length === 1 ? "gasto" : "gastos"}
                <span className="text-cifra text-neutral-950">
                  {formatearMonto(total)}
                </span>
              </p>
              {ingreso > 0 && (
                <>
                  <BarraProgreso porcentaje={(total / ingreso) * 100} />
                  <p>
                    {formatearPorcentaje((total / ingreso) * 100)} de tu ingreso
                  </p>
                </>
              )}
            </div>
            <button
              type="button"
              onClick={verResultado}
              className={`${claseBotonPrimario} w-full`}
            >
              Ver mi resultado
              <Icono nombre="flecha" />
            </button>
          </div>
        )
      }
    >
      <div className="flex flex-col gap-10">
        <CargaGasto formulario={entrada} alAgregar={agregarGasto} />

        {gastos.length === 0 ? (
          <>
            <section className={`${claseTarjeta} flex flex-col gap-2`}>
              <h2 className="titulo-seccion">Todavía no agregaste gastos</h2>
              <p className="leading-5">
                Empieza por los más grandes: alquiler, supermercado, servicios.
              </p>
              <button
                type="button"
                onClick={() => setValue("transacciones", GASTOS_EJEMPLO)}
                className={claseEnlace}
              >
                Usar gastos de ejemplo
              </button>
            </section>
            <button
              type="button"
              disabled
              className={`${claseBotonPrimario} w-full`}
            >
              Agrega al menos 1 gasto
            </button>
          </>
        ) : (
          <ul aria-label="Gastos cargados">
            {gastos.map(({ descripcion, valor }, indice) => (
              <li
                // biome-ignore lint/suspicious/noArrayIndexKey: puede haber gastos repetidos y las filas no tienen estado
                key={indice}
                className="flex min-h-13 items-center gap-2 border-t border-neutral-100"
              >
                <span className="min-w-0 flex-1 py-2 wrap-anywhere">
                  {descripcion}
                </span>
                <span className="font-semibold">{formatearMonto(valor)}</span>
                <button
                  type="button"
                  onClick={() => quitarGasto(indice)}
                  aria-label={`Eliminar ${descripcion}`}
                  className={`flex size-touch-min items-center justify-center rounded-pill text-neutral-600 transition-colors hover:bg-neutral-50 ${claseFoco}`}
                >
                  <Icono nombre="cerrar" className="size-4" />
                </button>
              </li>
            ))}
          </ul>
        )}
      </div>
    </EstructuraPaso>
  );
}
