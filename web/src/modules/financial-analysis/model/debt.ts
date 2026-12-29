export const DEUDA_SALUDABLE_MAXIMA = 20;
export const DEUDA_ATENCION_MAXIMA = 35;

export function calcularPorcentajeDeuda(monto: number, ingreso: number) {
  if (monto === 0) return 0;
  return Math.max(1, Math.round((monto / ingreso) * 100));
}

export function formatearPorcentajeDeuda(porcentaje: number) {
  return porcentaje > 100 ? "Más del 100%" : `${porcentaje}%`;
}

interface MensajeDeuda {
  tipo: "ok" | "atencion";
  titulo: string;
  detalle: string;
}

export function obtenerMensajeDeuda(porcentaje: number): MensajeDeuda {
  if (porcentaje === 0) {
    return {
      tipo: "ok",
      titulo: "No tienes deudas.",
      detalle: "Todo tu ingreso queda para tus gastos y tu ahorro.",
    };
  }
  if (porcentaje <= DEUDA_SALUDABLE_MAXIMA) {
    return {
      tipo: "ok",
      titulo: "Es un nivel saludable.",
      detalle: `Tus cuotas no pasan del ${DEUDA_SALUDABLE_MAXIMA}% de tu ingreso.`,
    };
  }
  if (porcentaje <= DEUDA_ATENCION_MAXIMA) {
    return {
      tipo: "atencion",
      titulo: "Está un poco por encima de lo saludable.",
      detalle: `Lo recomendable es que no pasen del ${DEUDA_SALUDABLE_MAXIMA}%.`,
    };
  }
  if (porcentaje < 100) {
    return {
      tipo: "atencion",
      titulo: "Tus cuotas pesan mucho en tu mes.",
      detalle: "En el resultado te mostramos por dónde empezar a bajarlas.",
    };
  }
  if (porcentaje === 100) {
    return {
      tipo: "atencion",
      titulo: "Todo tu ingreso se va en cuotas.",
      detalle: "Puedes seguir: te mostramos por dónde empezar.",
    };
  }
  return {
    tipo: "atencion",
    titulo: "Tus cuotas superan tu ingreso.",
    detalle:
      "Puedes seguir: igual lo analizamos y te mostramos por dónde empezar.",
  };
}
