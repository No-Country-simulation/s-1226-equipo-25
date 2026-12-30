import Link from "next/link";
import { FondoDegradado } from "@/shared/ui/GradientBackground";
import { Encabezado } from "@/shared/ui/Header";
import { Icono } from "@/shared/ui/Icon";
import {
  claseBotonCompacto,
  claseBotonPrimario,
  claseBotonSecundario,
} from "@/shared/ui/styles";

export function Bienvenida() {
  return (
    <div className="relative isolate flex min-h-dvh flex-col">
      <FondoDegradado variante="bienvenida" />
      <Encabezado>
        <div className="lg:hidden">
          <Link href="/examples" className={claseBotonCompacto}>
            Ver un ejemplo
          </Link>
        </div>
      </Encabezado>
      <main className="contenedor flex flex-col items-center gap-6 pt-12 pb-80 text-center lg:pt-21">
        <h1 className="titulo-portada max-w-80 entrada-0 lg:max-w-150 lg:text-balance">
          Descubre cómo está tu salud financiera
        </h1>
        <p className="max-w-90 text-balance leading-5 entrada-1 lg:max-w-105 lg:text-destacado">
          Carga tu ingreso, tus deudas y tus gastos. En 2 minutos sabes cómo
          estás y qué ajustar.
        </p>
        <div className="flex w-full flex-col items-center gap-4 pt-4 entrada-2">
          <div className="flex w-full justify-center gap-4">
            <Link
              href="/analysis/data"
              className={`${claseBotonPrimario} w-65 lg:w-75`}
            >
              Empezar
              <Icono nombre="flecha" />
            </Link>
            <div className="hidden lg:block">
              <Link href="/examples" className={`${claseBotonSecundario} w-75`}>
                Ver un ejemplo
              </Link>
            </div>
          </div>
          <p className="text-sm font-medium text-neutral-600">
            Sin registro ni conexión con tu banco
          </p>
        </div>
      </main>
    </div>
  );
}
