import type { ReactNode } from "react";
import { Icono } from "./Icon";

const TIPOS = {
  info: {
    icono: "info",
    caja: "border border-neutral-200 bg-neutral-0 text-neutral-600",
    colorIcono: "",
  },
  ok: { icono: "tilde", caja: "bg-neutral-50", colorIcono: "text-ok" },
  atencion: { icono: "alerta", caja: "bg-neutral-50", colorIcono: "text-warn" },
} as const;

interface AvisoProps {
  tipo?: keyof typeof TIPOS;
  children: ReactNode;
}

export function Aviso({ tipo = "info", children }: AvisoProps) {
  const { icono, caja, colorIcono } = TIPOS[tipo];
  return (
    <div
      className={`flex items-start gap-2.5 rounded-notice p-4 text-sm ${caja}`}
    >
      <Icono nombre={icono} className={`mt-0.5 size-4 ${colorIcono}`} />
      <div className="flex min-w-0 flex-col gap-2">{children}</div>
    </div>
  );
}
