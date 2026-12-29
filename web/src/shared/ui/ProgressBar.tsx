interface BarraProgresoProps {
  porcentaje: number;
  variante?: keyof typeof VARIANTES;
}

const VARIANTES = {
  dato: { pista: "h-3 bg-neutral-100", relleno: "bg-progreso" },
  categoria: { pista: "h-1.5 bg-neutral-200", relleno: "bg-neutral-950" },
  exceso: { pista: "h-1.5 bg-neutral-200", relleno: "bg-risk" },
};

// Decorativa: el valor siempre se muestra también como texto
export function BarraProgreso({
  porcentaje,
  variante = "dato",
}: BarraProgresoProps) {
  const { pista, relleno } = VARIANTES[variante];
  return (
    <div className={`overflow-hidden rounded-bar ${pista}`}>
      <div
        className={`h-full transition-[width] ${relleno}`}
        style={{ width: `${Math.min(porcentaje, 100)}%` }}
      />
    </div>
  );
}
