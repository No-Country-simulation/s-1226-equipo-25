interface ErrorCampoProps {
  id?: string;
  mensaje?: string;
}

export function ErrorCampo({ id, mensaje }: ErrorCampoProps) {
  if (!mensaje) return null;

  return (
    <p id={id} role="alert" className="text-sm text-danger">
      {mensaje}
    </p>
  );
}
