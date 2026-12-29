import type { NombreIcono } from "@/shared/ui/Icon";

export const CATEGORIAS = [
  "alimentacion",
  "transporte",
  "salud",
  "vivienda",
  "educacion",
  "ocio",
  "servicios",
  "otros",
] as const;

export type Categoria = (typeof CATEGORIAS)[number];

interface InfoCategoria {
  nombre: string;
  icono: NombreIcono;
}

export const INFO_CATEGORIAS: Record<Categoria, InfoCategoria> = {
  alimentacion: { nombre: "Alimentación", icono: "alimentacion" },
  transporte: { nombre: "Transporte", icono: "transporte" },
  salud: { nombre: "Salud", icono: "salud" },
  vivienda: { nombre: "Vivienda", icono: "vivienda" },
  educacion: { nombre: "Educación", icono: "educacion" },
  ocio: { nombre: "Ocio", icono: "ocio" },
  servicios: { nombre: "Servicios", icono: "servicios" },
  otros: { nombre: "Otros", icono: "otros" },
};

export function obtenerInfoCategoria(clave: string): InfoCategoria {
  return (
    INFO_CATEGORIAS[clave as Categoria] ?? { nombre: clave, icono: "otros" }
  );
}

export function sumarPorCategoria(
  transacciones: { categoria: Categoria; valor: number }[],
) {
  const resumen: Record<string, number> = {};
  for (const { categoria, valor } of transacciones) {
    resumen[categoria] = (resumen[categoria] ?? 0) + valor;
  }
  return resumen;
}
