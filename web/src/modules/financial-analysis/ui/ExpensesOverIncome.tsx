import { formatearMonto } from "@/shared/lib/format";
import { BarraProgreso } from "@/shared/ui/ProgressBar";

interface GastosSobreIngresoProps {
  ingreso: number;
  total: number;
}

export function GastosSobreIngreso({
  ingreso,
  total,
}: GastosSobreIngresoProps) {
  return (
    <>
      <dl className="my-auto flex flex-col gap-4 text-sm">
        <div className="flex items-center gap-4">
          <dt className="w-18 shrink-0">Tu ingreso</dt>
          <dd className="flex flex-1 items-center gap-4">
            <div className="flex-1">
              <BarraProgreso
                porcentaje={(ingreso / total) * 100}
                variante="categoria"
              />
            </div>
            {formatearMonto(ingreso)}
          </dd>
        </div>
        <div className="flex items-center gap-4">
          <dt className="w-18 shrink-0">Tus gastos</dt>
          <dd className="flex flex-1 items-center gap-4">
            <div className="flex-1">
              <BarraProgreso porcentaje={100} variante="exceso" />
            </div>
            {formatearMonto(total)}
          </dd>
        </div>
      </dl>
      <p className="text-ayuda font-medium">
        Tus gastos superan tu ingreso en {formatearMonto(total - ingreso)}.
      </p>
    </>
  );
}
