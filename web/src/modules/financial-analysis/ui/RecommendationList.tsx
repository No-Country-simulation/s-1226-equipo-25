import type { Recomendacion } from "../model/financial-analysis.types";

const MAXIMO_VISIBLE = 3;

interface ListaRecomendacionesProps {
  titulo: string;
  recomendaciones: Recomendacion[];
}

export function ListaRecomendaciones({
  titulo,
  recomendaciones,
}: ListaRecomendacionesProps) {
  return (
    <section className="flex flex-col gap-4.5">
      <h2 className="titulo-seccion">{titulo}</h2>
      <ol>
        {recomendaciones
          .slice(0, MAXIMO_VISIBLE)
          .map((recomendacion, indice) => {
            const { etiqueta, texto } =
              typeof recomendacion === "string"
                ? { etiqueta: null, texto: recomendacion }
                : recomendacion;
            return (
              <li
                key={texto}
                className="flex border-t border-neutral-200 py-4 leading-5"
              >
                {etiqueta && (
                  <span className="w-20 shrink-0 text-neutral-600">
                    {etiqueta}
                  </span>
                )}
                <span className={indice === 0 ? "font-semibold" : ""}>
                  {texto}
                </span>
              </li>
            );
          })}
      </ol>
    </section>
  );
}
