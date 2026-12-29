const formatoNumero = new Intl.NumberFormat("es-AR", {
  maximumFractionDigits: 0,
});

export function formatearNumero(valor: number) {
  return formatoNumero.format(valor);
}

export function formatearMonto(valor: number) {
  return `$${formatearNumero(valor)}`;
}

export function formatearPorcentaje(valor: number) {
  return `${formatoNumero.format(valor)}%`;
}
