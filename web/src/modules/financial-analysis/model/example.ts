import type { DatosAnalisis } from "./financial-analysis.schema";
import type { PerfilFinanciero } from "./financial-analysis.types";

interface Ejemplo {
  nombre: string;
  perfil: PerfilFinanciero;
  datos: DatosAnalisis;
}

const EJEMPLO_CON_DEUDAS: Ejemplo = {
  nombre: "Con deudas",
  perfil: "En observación",
  datos: {
    ingreso_mensual: 1_800_000,
    monto_deuda: 450_000,
    frecuencia_ahorro: "Media",
    transacciones: [
      { descripcion: "Supermercado", valor: 168_000 },
      { descripcion: "Alquiler", valor: 480_000 },
      { descripcion: "Transporte", valor: 120_000 },
      { descripcion: "Luz y gas", valor: 36_000 },
      { descripcion: "Netflix", valor: 16_000 },
    ],
  },
};

export const EJEMPLOS: Ejemplo[] = [
  {
    nombre: "Ordenada",
    perfil: "Saludable",
    datos: {
      ingreso_mensual: 1_800_000,
      monto_deuda: 180_000,
      frecuencia_ahorro: "Alta",
      transacciones: [
        { descripcion: "Alquiler", valor: 480_000 },
        { descripcion: "Supermercado", valor: 300_000 },
        { descripcion: "Transporte", valor: 150_000 },
        { descripcion: "Luz y gas", valor: 90_000 },
        { descripcion: "Cine y salidas", valor: 60_000 },
      ],
    },
  },
  EJEMPLO_CON_DEUDAS,
  {
    nombre: "Al límite",
    perfil: "En riesgo",
    datos: {
      ingreso_mensual: 1_800_000,
      monto_deuda: 720_000,
      frecuencia_ahorro: "Baja",
      transacciones: [
        { descripcion: "Alquiler", valor: 720_000 },
        { descripcion: "Supermercado", valor: 290_000 },
        { descripcion: "Transporte", valor: 130_000 },
        { descripcion: "Luz y gas", valor: 56_000 },
        { descripcion: "Netflix", valor: 40_000 },
        { descripcion: "Compras varias", valor: 400_000 },
        { descripcion: "Regalos", valor: 236_000 },
      ],
    },
  },
];

export const GASTOS_EJEMPLO = EJEMPLO_CON_DEUDAS.datos.transacciones;
