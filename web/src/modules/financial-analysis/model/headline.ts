import { formatearPorcentaje } from "@/shared/lib/format";
import { DEUDA_SALUDABLE_MAXIMA } from "./debt";
import type {
  AnalisisFinancieroResponse,
  PerfilFinanciero,
} from "./financial-analysis.types";
import type { Indicador } from "./indicators";

export const TITULO_RECOMENDACIONES: Record<PerfilFinanciero, string> = {
  Saludable: "Para seguir así",
  "En observación": "Qué puedes hacer",
  "En riesgo": "Tu primer paso",
};

interface Titular {
  titulo: string;
  detalle: string;
  // Indicador que ya cuenta el titular y no se repite en las tarjetas
  indicador: Indicador["id"];
}

export function obtenerTitular(
  { perfil_financiero, indicadores }: AnalisisFinancieroResponse,
  niveles: Indicador[],
  porcentajeDeuda: number,
): Titular | null {
  const { ingreso_mensual, total_gastos, frecuencia_ahorro } = indicadores;
  const alertas = niveles
    .filter(({ nivel }) => nivel !== "bien")
    .map(({ id }) => id);

  if (perfil_financiero === "Saludable") {
    if (alertas.length > 0 || frecuencia_ahorro !== "Alta") return null;
    return {
      titulo: "Vas por buen camino, sigue así",
      detalle:
        "Tus gastos y tus deudas están en un rango sano, y ahorras todos los meses.",
      indicador: "ahorro",
    };
  }

  if (perfil_financiero === "En observación") {
    if (alertas.length !== 1 || alertas[0] !== "deuda") return null;
    return {
      titulo: "Vas bien, pero tus deudas piden atención",
      detalle: `El ${porcentajeDeuda}% de tu ingreso va a pagar deudas. Lo saludable es hasta ${DEUDA_SALUDABLE_MAXIMA}%.`,
      indicador: "deuda",
    };
  }

  if (porcentajeDeuda > 100) {
    return {
      titulo: "Tus cuotas superan lo que ganas",
      detalle:
        "Tus cuotas son más del 100% de tu ingreso. Empecemos por un paso a la vez.",
      indicador: "deuda",
    };
  }
  if (total_gastos > ingreso_mensual) {
    return {
      titulo: "Este mes gastas más de lo que ganas",
      detalle: `Tus gastos son el ${formatearPorcentaje((total_gastos / ingreso_mensual) * 100)} de tu ingreso. Empecemos por un paso a la vez.`,
      indicador: "gasto",
    };
  }
  return null;
}
