import { Icono, type NombreIcono } from "@/shared/ui/Icon";
import type { Indicador, NivelIndicador } from "../model/indicators";

const NIVELES: Record<
  NivelIndicador,
  { nombre: string; icono: NombreIcono; className: string }
> = {
  bien: { nombre: "Bien", icono: "tilde", className: "text-ok" },
  atencion: { nombre: "Atención", icono: "alerta", className: "text-warn" },
  alto: { nombre: "Alto", icono: "riesgo", className: "text-risk" },
};

export function ListaIndicadores({
  indicadores,
}: {
  indicadores: Indicador[];
}) {
  return (
    <section className="h-full">
      <h2 className="sr-only">Tus indicadores</h2>
      <ul className="grid grid-cols-2 gap-2 xl:h-full xl:grid-cols-1 xl:gap-4">
        {indicadores.map(({ id, nombre, valor, nivel }) => {
          const { nombre: estado, icono, className } = NIVELES[nivel];
          return (
            <li
              key={id}
              className="flex min-h-40 min-w-0 flex-col justify-between gap-4 rounded-card bg-neutral-50 p-4.5"
            >
              <p className="max-w-28 text-sm leading-4.5 text-neutral-600">
                {nombre}
              </p>
              <p
                className={`text-[1.75rem] leading-none tracking-tight ${/^\d/.test(valor) ? "xl:text-cifra" : "xl:text-[2rem]"}`}
              >
                {valor}
              </p>
              <p
                className={`flex items-center gap-1.5 text-sm font-medium ${className}`}
              >
                <Icono nombre={icono} className="size-4" />
                {estado}
              </p>
            </li>
          );
        })}
      </ul>
    </section>
  );
}
