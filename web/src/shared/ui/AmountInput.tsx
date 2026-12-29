"use client";

import { type ComponentProps, useState } from "react";
import { formatearNumero } from "../lib/format";
import { claseCampo } from "./styles";

interface CampoMontoProps
  extends Omit<ComponentProps<"input">, "value" | "onChange" | "type"> {
  valor: number;
  alCambiar: (valor: number) => void;
}

// Muestra solo dígitos mientras se edita y el monto con formato al salir
export function CampoMonto({
  valor,
  alCambiar,
  onBlur,
  onFocus,
  className = "",
  ...props
}: CampoMontoProps) {
  const [editando, setEditando] = useState(false);
  const vacio = valor === undefined || Number.isNaN(valor);
  const texto = editando ? String(valor) : formatearNumero(valor);

  return (
    <div className={`relative ${className}`}>
      <span
        aria-hidden="true"
        className="pointer-events-none absolute inset-y-0 left-4 flex items-center"
      >
        $
      </span>
      <input
        {...props}
        type="text"
        inputMode="numeric"
        autoComplete="off"
        value={vacio ? "" : texto}
        onChange={(e) => {
          // Montos en pesos enteros: se descartan los decimales tras la coma
          const digitos = e.target.value
            .split(",")[0]
            .replace(/\D/g, "")
            .slice(0, 12);
          alCambiar(digitos ? Number(digitos) : Number.NaN);
        }}
        onFocus={(e) => {
          setEditando(true);
          onFocus?.(e);
        }}
        onBlur={(e) => {
          setEditando(false);
          onBlur?.(e);
        }}
        className={`${claseCampo} pl-8`}
      />
    </div>
  );
}
