import type { Metadata } from "next";
import { PasoGastos } from "@/modules/financial-analysis/ui/ExpensesStep";

export const metadata: Metadata = { title: "Tus gastos | Finance AI" };

export default function PaginaGastos() {
  return <PasoGastos />;
}
