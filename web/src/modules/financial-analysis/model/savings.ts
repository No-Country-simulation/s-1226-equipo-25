import type { FrecuenciaAhorro } from "./financial-analysis.schema";

export const INFO_AHORRO: Record<FrecuenciaAhorro, { nombre: string }> = {
  Baja: { nombre: "Casi nunca" },
  Media: { nombre: "A veces" },
  Alta: { nombre: "Siempre" },
};
