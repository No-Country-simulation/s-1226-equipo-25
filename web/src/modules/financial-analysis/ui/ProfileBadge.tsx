import { Icono, type NombreIcono } from "@/shared/ui/Icon";
import type { PerfilFinanciero } from "../model/financial-analysis.types";

const ESTILOS: Record<
  PerfilFinanciero,
  { icono: NombreIcono; className: string }
> = {
  Saludable: { icono: "tilde", className: "text-ok-600" },
  "En observación": { icono: "alerta", className: "text-warn" },
  "En riesgo": { icono: "riesgo", className: "text-risk-600" },
};

export function InsigniaPerfil({ perfil }: { perfil: PerfilFinanciero }) {
  const { icono, className } = ESTILOS[perfil];

  return (
    <span
      className={`inline-flex items-center gap-1.5 self-start text-sm font-semibold ${className}`}
    >
      <Icono nombre={icono} className="size-4" />
      {perfil}
    </span>
  );
}
