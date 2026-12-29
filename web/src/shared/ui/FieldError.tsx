import { Icono } from "./Icon";

interface ErrorCampoProps {
  id?: string;
  mensaje?: string;
}

export function ErrorCampo({ id, mensaje }: ErrorCampoProps) {
  if (!mensaje) return null;

  return (
    <p
      id={id}
      role="alert"
      className="flex items-start gap-1.5 text-ayuda text-risk"
    >
      <Icono nombre="riesgo" className="mt-px size-4" />
      {mensaje}
    </p>
  );
}
