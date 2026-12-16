import type { AnalisisFinancieroRequest } from "../model/financial-analysis.schema";

interface ResumenEnvioProps {
  solicitud: AnalisisFinancieroRequest;
}

export function ResumenEnvio({ solicitud }: ResumenEnvioProps) {
  return (
    <section
      aria-live="polite"
      className="flex w-full flex-col gap-3 rounded-md border border-border-subtle p-4"
    >
      <h2 className="font-semibold">Datos enviados correctamente</h2>
      <p className="text-sm text-muted">
        Esta es la información que se envió para el análisis:
      </p>
      <pre className="overflow-x-auto rounded-md bg-background p-3 font-mono text-xs">
        {JSON.stringify(solicitud, null, 2)}
      </pre>
    </section>
  );
}
