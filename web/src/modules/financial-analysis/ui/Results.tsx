"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useFormContext } from "react-hook-form";
import { formatearPorcentaje } from "@/shared/lib/format";
import { FondoDegradado } from "@/shared/ui/GradientBackground";
import { Encabezado } from "@/shared/ui/Header";
import {
  claseBotonCompacto,
  claseBotonPrimario,
  claseBotonSecundario,
} from "@/shared/ui/styles";
import { useAnalisis } from "../hooks/AnalysisProvider";
import { sumarPorCategoria } from "../model/categories";
import { calcularPorcentajeDeuda } from "../model/debt";
import type { DatosAnalisis } from "../model/financial-analysis.schema";
import { obtenerTitular, TITULO_RECOMENDACIONES } from "../model/headline";
import { calcularIndicadores } from "../model/indicators";
import { AnalisisError } from "./AnalysisError";
import { AnalisisCargando } from "./AnalysisLoading";
import { TarjetaGastos } from "./ExpensesCard";
import { ListaIndicadores } from "./IndicatorList";
import { InsigniaPerfil } from "./ProfileBadge";
import { ListaRecomendaciones } from "./RecommendationList";

function describirConfianza(probabilidad: number) {
  if (probabilidad >= 0.8) return "alta";
  return probabilidad >= 0.6 ? "media" : "baja";
}

export function Resultado() {
  const router = useRouter();
  const { reset } = useFormContext<DatosAnalisis>();
  const { datos, resultado, clasificadas, error, esEjemplo, ...analisis } =
    useAnalisis();

  if (!datos) {
    return (
      <>
        <Encabezado />
        <main className="contenedor flex flex-col items-start gap-6 py-10 lg:py-24">
          <h1 className="titulo-pantalla">Todavía no hay un resultado</h1>
          <p className="text-neutral-600">
            No guardamos tus datos, así que al recargar la página hay que
            cargarlos de nuevo.
          </p>
          <Link href="/analysis/data" className={claseBotonPrimario}>
            Empezar
          </Link>
        </main>
      </>
    );
  }

  const cantidadGastos = datos.transacciones.length;

  if (error) {
    return (
      <AnalisisError
        cantidadGastos={cantidadGastos}
        alReintentar={() => analisis.analizar(datos, esEjemplo)}
      />
    );
  }

  if (!resultado) {
    return (
      <AnalisisCargando
        cantidadGastos={cantidadGastos}
        gastosClasificados={Boolean(clasificadas)}
      />
    );
  }

  const { perfil_financiero, probabilidad, indicadores } = resultado;
  const porcentajeDeuda = calcularPorcentajeDeuda(
    datos.monto_deuda,
    datos.ingreso_mensual,
  );
  const niveles = calcularIndicadores(indicadores, porcentajeDeuda);
  const titular = obtenerTitular(resultado, niveles, porcentajeDeuda);
  const confianza = describirConfianza(probabilidad);

  function probarOtroEscenario() {
    reset();
    analisis.reiniciar();
    router.push("/analysis/data");
  }

  return (
    <div className="relative isolate">
      <FondoDegradado variante={perfil_financiero} />
      <Encabezado volverA={esEjemplo ? "/examples" : "/analysis/expenses"}>
        <div className="lg:hidden">
          <Link href="/analysis/data" className={claseBotonCompacto}>
            Editar mis datos
          </Link>
        </div>
        <div className="hidden gap-2 lg:flex">
          <Link href="/analysis/data" className={claseBotonSecundario}>
            Editar mis datos
          </Link>
          <button
            type="button"
            onClick={probarOtroEscenario}
            className={claseBotonPrimario}
          >
            Probar otro escenario
          </button>
        </div>
      </Encabezado>

      <main className="contenedor flex flex-col gap-14 pt-64 pb-12 lg:pt-63 lg:pb-20">
        <div className="grid items-end gap-4 entrada-0 lg:grid-cols-[minmax(0,1fr)_364px] lg:gap-16">
          {titular ? (
            <>
              <div className="flex flex-col gap-3.5">
                <InsigniaPerfil perfil={perfil_financiero} />
                <h1 className="titulo-pantalla lg:max-w-165">
                  {titular.titulo}
                </h1>
              </div>
              <p className="leading-5 lg:text-destacado">{titular.detalle}</p>
            </>
          ) : (
            <h1>
              <InsigniaPerfil perfil={perfil_financiero} />
            </h1>
          )}
        </div>

        <div className="grid items-start gap-x-16 gap-y-14 [grid-template-areas:'indicadores'_'pasos'_'gastos'_'cierre'] lg:grid-cols-2 lg:[grid-template-areas:'pasos_indicadores'_'cierre_gastos'] xl:grid-cols-[minmax(0,1fr)_590px]">
          <div className="[grid-area:pasos] entrada-2">
            <ListaRecomendaciones
              titulo={TITULO_RECOMENDACIONES[perfil_financiero]}
              recomendaciones={resultado.recomendaciones}
            />
          </div>
          <div className="contents xl:grid xl:grid-cols-[216px_minmax(0,1fr)] xl:gap-4 xl:[grid-column:2] xl:[grid-row:1/span_2]">
            <div className="[grid-area:indicadores] entrada-1 xl:h-full xl:[grid-area:auto]">
              <ListaIndicadores
                indicadores={niveles.filter(
                  ({ id }) => id !== titular?.indicador,
                )}
              />
            </div>
            <div className="min-w-0 [grid-area:gastos] entrada-3 xl:[grid-area:auto]">
              <TarjetaGastos
                ingreso={indicadores.ingreso_mensual}
                total={indicadores.total_gastos}
                resumen={
                  clasificadas
                    ? sumarPorCategoria(clasificadas)
                    : resultado.resumen_gastos
                }
              />
            </div>
          </div>
          <div className="flex flex-col gap-5 [grid-area:cierre] entrada-4">
            <button
              type="button"
              onClick={probarOtroEscenario}
              className={`${claseBotonPrimario} w-full lg:max-w-110`}
            >
              Probar otro escenario
            </button>
            <p className="text-center leading-5 text-balance text-neutral-600 lg:text-left">
              Confianza {confianza}, {formatearPorcentaje(probabilidad * 100)}.{" "}
              {confianza !== "alta" &&
                "Con más gastos cargados, el resultado es más preciso. "}
              Es orientativo y no reemplaza el consejo de un profesional.
            </p>
          </div>
        </div>
      </main>
    </div>
  );
}
