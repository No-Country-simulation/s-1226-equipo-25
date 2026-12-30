import type { StaticImageData } from "next/image";
import type { CSSProperties } from "react";
import analisisDesktop from "../assets/gradients/analysis-desktop.webp";
import analisisMobile from "../assets/gradients/analysis-mobile.webp";
import errorDesktop from "../assets/gradients/error-desktop.webp";
import errorMobile from "../assets/gradients/error-mobile.webp";
import saludableMobile from "../assets/gradients/healthy-mobile.webp";
import riesgoDesktop from "../assets/gradients/risk-desktop.webp";
import riesgoMobile from "../assets/gradients/risk-mobile.webp";
import observacionDesktop from "../assets/gradients/warning-desktop.webp";
import observacionMobile from "../assets/gradients/warning-mobile.webp";
import bienvenidaDesktop from "../assets/gradients/welcome-desktop.webp";
import bienvenidaMobile from "../assets/gradients/welcome-mobile.webp";

// Provisorio: falta la imagen de Saludable para desktop
const SALUDABLE_DESKTOP =
  "linear-gradient(to bottom, transparent 15%, var(--color-neutral-25) 90%), radial-gradient(75% 65% at 55% 5%, var(--color-ok-600), var(--color-ok-400) 50%, var(--color-ok-100) 100%)";

const obtenerUrl = ({ src }: StaticImageData) => `url("${src}")`;

const POSICION_BIENVENIDA = "bottom-0 h-181 md:h-237";
const POSICION_ANALISIS = "top-0 h-140 md:h-157.5";
const POSICION_RESULTADO = "top-0 h-135 md:h-157.5";

const FONDOS = {
  bienvenida: {
    posicion: POSICION_BIENVENIDA,
    mobile: obtenerUrl(bienvenidaMobile),
    desktop: obtenerUrl(bienvenidaDesktop),
  },
  analisis: {
    posicion: POSICION_ANALISIS,
    mobile: obtenerUrl(analisisMobile),
    desktop: obtenerUrl(analisisDesktop),
  },
  error: {
    posicion: POSICION_ANALISIS,
    mobile: obtenerUrl(errorMobile),
    desktop: obtenerUrl(errorDesktop),
  },
  Saludable: {
    posicion: POSICION_RESULTADO,
    mobile: obtenerUrl(saludableMobile),
    desktop: SALUDABLE_DESKTOP,
  },
  "En observación": {
    posicion: POSICION_RESULTADO,
    mobile: obtenerUrl(observacionMobile),
    desktop: obtenerUrl(observacionDesktop),
  },
  "En riesgo": {
    posicion: POSICION_RESULTADO,
    mobile: obtenerUrl(riesgoMobile),
    desktop: obtenerUrl(riesgoDesktop),
  },
};

interface FondoDegradadoProps {
  variante: keyof typeof FONDOS;
  animado?: boolean;
}

// El contenedor necesita `relative isolate`.
// Va como fondo CSS para que cada pantalla descargue solo su versión
export function FondoDegradado({
  variante,
  animado = false,
}: FondoDegradadoProps) {
  const { posicion, mobile, desktop } = FONDOS[variante];
  return (
    <div
      aria-hidden="true"
      className="pointer-events-none absolute inset-0 -z-10 overflow-hidden"
    >
      <div
        className={`absolute inset-x-0 bg-(image:--fondo-mobile) bg-size-[100%_100%] md:bg-(image:--fondo-desktop) ${posicion} ${animado ? "origin-top motion-safe:animate-respiracion" : ""}`}
        style={
          {
            "--fondo-mobile": mobile,
            "--fondo-desktop": desktop,
          } as CSSProperties
        }
      />
    </div>
  );
}
