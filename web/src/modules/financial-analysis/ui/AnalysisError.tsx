import Link from "next/link";
import { FondoDegradado } from "@/shared/ui/GradientBackground";
import { Encabezado } from "@/shared/ui/Header";
import { claseBotonPrimario, claseBotonSecundario } from "@/shared/ui/styles";

interface AnalisisErrorProps {
  cantidadGastos: number;
  alReintentar: () => void;
}

export function AnalisisError({
  cantidadGastos,
  alReintentar,
}: AnalisisErrorProps) {
  return (
    <div className="relative isolate flex min-h-dvh flex-col">
      <FondoDegradado variante="error" />
      <Encabezado />
      <main className="contenedor flex flex-col gap-10 pt-86 pb-12 lg:items-center lg:pt-55 lg:text-center">
        <div
          role="alert"
          className="flex flex-col gap-4 entrada-0 lg:items-center"
        >
          <h1 className="titulo-pantalla lg:max-w-150">
            No pudimos terminar el análisis
          </h1>
          <p className="leading-5 lg:max-w-140 lg:text-destacado">
            Fue un problema de nuestro lado. Tus datos y{" "}
            {cantidadGastos === 1
              ? "tu gasto siguen cargados"
              : `tus ${cantidadGastos} gastos siguen cargados`}
            : puedes intentarlo de nuevo.
          </p>
        </div>
        <div className="flex w-full flex-col gap-2 entrada-1 lg:max-w-110">
          <button
            type="button"
            onClick={alReintentar}
            className={claseBotonPrimario}
          >
            Reintentar
          </button>
          <Link href="/analysis/data" className={claseBotonSecundario}>
            Editar mis datos
          </Link>
        </div>
      </main>
    </div>
  );
}
