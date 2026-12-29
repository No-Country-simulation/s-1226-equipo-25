import {
  ArrowRight,
  Bus,
  Check,
  ChevronLeft,
  CircleAlert,
  Clapperboard,
  Ellipsis,
  GraduationCap,
  HeartPulse,
  House,
  Info,
  Landmark,
  Lock,
  Plus,
  ShoppingBasket,
  TriangleAlert,
  User,
  X,
  Zap,
} from "lucide-react";

const ICONOS = {
  alerta: TriangleAlert,
  banco: Landmark,
  candado: Lock,
  cerrar: X,
  flecha: ArrowRight,
  info: Info,
  mas: Plus,
  persona: User,
  riesgo: CircleAlert,
  tilde: Check,
  volver: ChevronLeft,

  alimentacion: ShoppingBasket,
  educacion: GraduationCap,
  ocio: Clapperboard,
  otros: Ellipsis,
  // Provisorio: falta definirlo en el design system
  salud: HeartPulse,
  servicios: Zap,
  transporte: Bus,
  vivienda: House,
};

export type NombreIcono = keyof typeof ICONOS;

interface IconoProps {
  nombre: NombreIcono;
  className?: string;
}

export function Icono({ nombre, className = "size-5" }: IconoProps) {
  const Componente = ICONOS[nombre];
  return (
    <Componente
      aria-hidden="true"
      strokeWidth={1.8}
      className={`shrink-0 ${className}`}
    />
  );
}
