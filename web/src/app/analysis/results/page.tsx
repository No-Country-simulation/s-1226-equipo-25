import type { Metadata } from "next";
import { Resultado } from "@/modules/financial-analysis/ui/Results";

export const metadata: Metadata = { title: "Tu resultado | Finance AI" };

export default function PaginaResultado() {
  return <Resultado />;
}
