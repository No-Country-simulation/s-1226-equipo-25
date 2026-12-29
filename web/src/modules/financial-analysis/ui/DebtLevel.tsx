import { Aviso } from "@/shared/ui/Notice";
import { BarraProgreso } from "@/shared/ui/ProgressBar";
import {
  calcularPorcentajeDeuda,
  formatearPorcentajeDeuda,
  obtenerMensajeDeuda,
} from "../model/debt";

interface NivelDeudaProps {
  monto: number;
  ingreso: number;
}

export function NivelDeuda({ monto, ingreso }: NivelDeudaProps) {
  if (!(monto >= 0 && ingreso > 0)) {
    return (
      <div className="flex flex-col gap-2">
        <BarraProgreso porcentaje={0} />
        <p className="text-sm text-neutral-600">
          Aquí verás qué parte de tu ingreso es.
        </p>
      </div>
    );
  }

  const porcentaje = calcularPorcentajeDeuda(monto, ingreso);
  const { tipo, titulo, detalle } = obtenerMensajeDeuda(porcentaje);

  return (
    <div className="flex flex-col gap-3">
      <p className="flex flex-wrap items-baseline gap-x-2 gap-y-1">
        <span className="text-cifra">
          {formatearPorcentajeDeuda(porcentaje)}
        </span>
        <span className="text-sm text-neutral-600">de tu ingreso</span>
      </p>
      <BarraProgreso porcentaje={porcentaje} />
      <div aria-live="polite">
        <Aviso tipo={tipo}>
          <p>
            <strong className="font-semibold">{titulo}</strong> {detalle}
          </p>
        </Aviso>
      </div>
    </div>
  );
}
