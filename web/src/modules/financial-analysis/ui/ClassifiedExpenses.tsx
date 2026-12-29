import { formatearMonto } from "@/shared/lib/format";
import { claseFoco, claseTarjeta } from "@/shared/ui/styles";
import {
  CATEGORIAS,
  type Categoria,
  INFO_CATEGORIAS,
} from "../model/categories";
import type { TransaccionClasificada } from "../model/financial-analysis.types";

interface GastosClasificadosProps {
  transacciones: TransaccionClasificada[];
  alCambiarCategoria: (indice: number, categoria: Categoria) => void;
}

export function GastosClasificados({
  transacciones,
  alCambiarCategoria,
}: GastosClasificadosProps) {
  return (
    <section className={claseTarjeta}>
      <h2 className="titulo-seccion">
        {transacciones.length === 1
          ? "Tu gasto clasificado"
          : `Tus ${transacciones.length} gastos clasificados`}
      </h2>
      <ul>
        {transacciones.map(({ descripcion, valor, categoria }, indice) => (
          <li
            // biome-ignore lint/suspicious/noArrayIndexKey: la lista no se reordena y puede tener gastos repetidos
            key={indice}
            className="flex flex-wrap items-center justify-between gap-x-3 gap-y-1 border-b border-neutral-200 py-2 text-sm last:border-b-0"
          >
            <span className="min-w-0 basis-full wrap-anywhere sm:flex-1 sm:basis-0">
              {descripcion}
            </span>
            <span>{formatearMonto(valor)}</span>
            <select
              aria-label={`Categoría de ${descripcion}`}
              value={categoria}
              onChange={(e) =>
                alCambiarCategoria(indice, e.target.value as Categoria)
              }
              className={`h-touch-min rounded-pill border border-neutral-400 bg-neutral-0 px-3 ${claseFoco}`}
            >
              {CATEGORIAS.map((opcion) => (
                <option key={opcion} value={opcion}>
                  {INFO_CATEGORIAS[opcion].nombre}
                </option>
              ))}
            </select>
          </li>
        ))}
      </ul>
    </section>
  );
}
