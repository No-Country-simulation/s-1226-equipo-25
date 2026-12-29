import { z } from "zod";

// Basado en los schemas del contrato de Swagger

export const FRECUENCIAS_AHORRO = ["Baja", "Media", "Alta"] as const;

export const GASTOS_MAXIMOS = 50;

export const transaccionSchema = z.object({
  descripcion: z.string().trim().min(1, "Ingresa en qué gastaste"),
  valor: z
    .number({ error: "El monto tiene que ser mayor a 0" })
    .positive("El monto tiene que ser mayor a 0"),
});

export const analisisFinancieroRequestSchema = z.object({
  ingreso_mensual: z
    .number({ error: "Ingresa un monto mayor a 0" })
    .positive("Ingresa un monto mayor a 0"),
  nivel_endeudamiento: z
    .number({ error: "Indica tu nivel de endeudamiento" })
    .min(0, "El mínimo es 0%")
    .max(100, "El máximo es 100%"),
  frecuencia_ahorro: z.enum(FRECUENCIAS_AHORRO, {
    error: "Elige una opción",
  }),
  transacciones: z
    .array(transaccionSchema)
    .min(1, "Agrega al menos un gasto")
    .max(GASTOS_MAXIMOS, `Puedes cargar hasta ${GASTOS_MAXIMOS} gastos`),
});

// La deuda se carga como monto y se envía como porcentaje del ingreso
export const datosAnalisisSchema = analisisFinancieroRequestSchema
  .omit({ nivel_endeudamiento: true })
  .extend({
    monto_deuda: z
      .number({ error: "Ingresa un monto. Si no tienes deudas, pon 0" })
      .min(0, "El monto no puede ser negativo"),
  });

export type DatosAnalisis = z.infer<typeof datosAnalisisSchema>;

export function crearSolicitud({
  monto_deuda,
  ...datos
}: DatosAnalisis): AnalisisFinancieroRequest {
  const porcentaje = (monto_deuda / datos.ingreso_mensual) * 100;
  return {
    ...datos,
    // El contrato acepta hasta 100
    nivel_endeudamiento: Math.min(100, Math.round(porcentaje * 100) / 100),
  };
}

export type Transaccion = z.infer<typeof transaccionSchema>;
export type FrecuenciaAhorro = (typeof FRECUENCIAS_AHORRO)[number];
export type AnalisisFinancieroRequest = z.infer<
  typeof analisisFinancieroRequestSchema
>;
