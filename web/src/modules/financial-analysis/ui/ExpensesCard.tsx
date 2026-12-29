import { formatearMonto, formatearPorcentaje } from "@/shared/lib/format";
import { claseTarjeta } from "@/shared/ui/styles";
import { GastosPorCategoria } from "./ExpensesByCategory";
import { GastosSobreIngreso } from "./ExpensesOverIncome";

const PORCENTAJE_OTROS_AVISO = 30;

interface TarjetaGastosProps {
  ingreso: number;
  total: number;
  resumen: Record<string, number>;
}

export function TarjetaGastos({ ingreso, total, resumen }: TarjetaGastosProps) {
  const superaIngreso = total > ingreso;
  const porcentajeOtros = ((resumen.otros ?? 0) / total) * 100;

  return (
    <section className={`${claseTarjeta} flex h-full flex-col gap-5`}>
      <div className="flex flex-col gap-1.5">
        <div className="flex flex-wrap items-baseline justify-between gap-x-4">
          <h2 className="titulo-seccion">Tus gastos</h2>
          <p className="text-xl font-medium">{formatearMonto(total)}</p>
        </div>
        {!superaIngreso && (
          <p className="text-sm">
            Qué parte de tus gastos se lleva cada categoría.
          </p>
        )}
      </div>
      {superaIngreso ? (
        <GastosSobreIngreso ingreso={ingreso} total={total} />
      ) : (
        <GastosPorCategoria resumen={resumen} total={total} />
      )}
      {porcentajeOtros >= PORCENTAJE_OTROS_AVISO && (
        <p className="text-sm leading-4.5 text-neutral-600">
          El {formatearPorcentaje(porcentajeOtros)} de tus gastos quedó en
          Otros. Revisa sus categorías para un resultado más preciso.
        </p>
      )}
    </section>
  );
}
