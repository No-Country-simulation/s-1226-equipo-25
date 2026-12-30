import { formatearMonto, formatearPorcentaje } from "@/shared/lib/format";
import { Icono } from "@/shared/ui/Icon";
import { BarraProgreso } from "@/shared/ui/ProgressBar";
import { obtenerInfoCategoria } from "../model/categories";

interface GastosPorCategoriaProps {
  resumen: Record<string, number>;
  total: number;
}

export function GastosPorCategoria({
  resumen,
  total,
}: GastosPorCategoriaProps) {
  const categorias = Object.entries(resumen).sort(([, a], [, b]) => b - a);

  return (
    <ul className="flex flex-col gap-4">
      {categorias.map(([clave, valor]) => {
        const { nombre, icono } = obtenerInfoCategoria(clave);
        const porcentaje = (valor / total) * 100;
        return (
          <li key={clave} className="flex flex-col">
            <p className="flex items-center justify-between gap-4">
              <span className="flex min-w-0 items-center gap-2">
                <Icono nombre={icono} className="size-4.5" />
                {nombre}
              </span>
              <span className="text-sm font-semibold">
                {formatearMonto(valor)}
              </span>
            </p>
            <div className="flex items-center gap-2">
              <div className="flex-1">
                <BarraProgreso porcentaje={porcentaje} variante="categoria" />
              </div>
              <span className="w-10 text-right text-sm text-neutral-600">
                {formatearPorcentaje(porcentaje)}
              </span>
            </div>
          </li>
        );
      })}
    </ul>
  );
}
