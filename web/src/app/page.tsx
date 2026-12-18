import { Suspense } from "react";
import { FormularioAnalisis } from "@/modules/financial-analysis/ui/Form";

export default function Inicio() {
  return (
    <div className="flex flex-1 flex-col bg-background font-sans">
      <header className="border-b border-border-subtle bg-surface px-6 py-4">
        <span className="font-semibold">FinanceAI</span>
      </header>
      <main className="mx-auto flex w-full max-w-2xl flex-col gap-6 px-6 py-12">
        <div>
          <h1 className="text-2xl font-semibold">Análisis financiero</h1>
          <p className="text-sm text-muted">
            Ingresá tus datos para evaluar tu salud financiera.
          </p>
        </div>
        <div className="rounded-md border border-border-subtle bg-surface p-6 shadow-sm">
          <Suspense
            fallback={
              <p className="text-sm text-muted">Cargando formulario...</p>
            }
          >
            <FormularioAnalisis />
          </Suspense>
        </div>
      </main>
    </div>
  );
}
