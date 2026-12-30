import Link from "next/link";
import type { ReactNode } from "react";
import { Encabezado } from "@/shared/ui/Header";
import { Icono } from "@/shared/ui/Icon";
import { claseVolver } from "@/shared/ui/styles";

interface EstructuraPasoProps {
  paso: 1 | 2;
  volverA: string;
  titulo: string;
  ayuda: string;
  ayudaDesktop: string;
  pie?: ReactNode;
  children: ReactNode;
}

export function EstructuraPaso({
  paso,
  volverA,
  titulo,
  ayuda,
  ayudaDesktop,
  pie,
  children,
}: EstructuraPasoProps) {
  return (
    <>
      <Encabezado volverA={volverA}>
        <p className="text-sm text-neutral-600">Paso {paso} de 2</p>
      </Encabezado>
      <main className="contenedor flex flex-1 flex-col pt-4 pb-12 lg:pt-3 lg:pb-20">
        <div className="hidden lg:block">
          <Link href={volverA} className={claseVolver}>
            <Icono nombre="volver" className="size-4" />
            Volver
          </Link>
        </div>
        <div className="grid flex-1 content-start gap-y-8 lg:content-stretch lg:grid-cols-2 lg:grid-rows-[auto_1fr] lg:gap-x-16 lg:pt-10">
          <div className="flex flex-col gap-2 lg:gap-7">
            <h1 className="titulo-pantalla">{titulo}</h1>
            <p className="text-neutral-600 lg:max-w-125 lg:text-destacado">
              {ayuda}
              <span className="hidden lg:inline"> {ayudaDesktop}</span>
            </p>
          </div>
          <div className="w-full min-w-0 lg:row-span-2 lg:max-w-137 lg:justify-self-end lg:pt-4">
            {children}
          </div>
          {pie && (
            <div className="w-full lg:sticky lg:bottom-20 lg:max-w-110 lg:self-end">
              {pie}
            </div>
          )}
        </div>
      </main>
    </>
  );
}
