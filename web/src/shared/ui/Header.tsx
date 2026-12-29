import Link from "next/link";
import type { ReactNode } from "react";
import { Icono } from "./Icon";
import { claseBotonCircular, claseFoco } from "./styles";

interface EncabezadoProps {
  // En mobile, la flecha de volver ocupa el lugar del nombre
  volverA?: string;
  children?: ReactNode;
}

export function Encabezado({ volverA, children }: EncabezadoProps) {
  return (
    <header className="contenedor flex min-h-19 items-center justify-between gap-4 py-4 lg:min-h-17">
      {volverA && (
        <div className="lg:hidden">
          <Link
            href={volverA}
            aria-label="Volver"
            className={claseBotonCircular}
          >
            <Icono nombre="volver" />
          </Link>
        </div>
      )}
      <div className={volverA ? "hidden lg:block" : ""}>
        <Link
          href="/"
          className={`text-xl font-medium tracking-tight ${claseFoco}`}
        >
          Finance AI
        </Link>
      </div>
      {children}
    </header>
  );
}
