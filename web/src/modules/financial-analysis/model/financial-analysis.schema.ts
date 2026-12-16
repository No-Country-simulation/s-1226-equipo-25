import { z } from "zod";

// Basado en los schemas del contrato de Swagger

export const FRECUENCIAS_AHORRO = ["Baja", "Media", "Alta"] as const;

export const transaccionSchema = z.object({
  descripcion: z.string().trim().min(1, "Ingresá una descripción"),
  valor: z
    .number({ error: "Ingresá un valor numérico" })
    .positive("El valor debe ser mayor a 0"),
});

export const analisisFinancieroRequestSchema = z.object({
  ingreso_mensual: z
    .number({ error: "Ingresá tu ingreso mensual" })
    .positive("El ingreso mensual debe ser mayor a 0"),
  nivel_endeudamiento: z
    .number({ error: "Indicá tu nivel de endeudamiento" })
    .min(0, "El mínimo es 0%")
    .max(100, "El máximo es 100%"),
  frecuencia_ahorro: z.enum(FRECUENCIAS_AHORRO, {
    error: "Seleccioná una frecuencia de ahorro",
  }),
  transacciones: z
    .array(transaccionSchema)
    .min(1, "Agregá al menos una transacción"),
});

export type Transaccion = z.infer<typeof transaccionSchema>;
export type FrecuenciaAhorro = (typeof FRECUENCIAS_AHORRO)[number];
export type AnalisisFinancieroRequest = z.infer<
  typeof analisisFinancieroRequestSchema
>;
