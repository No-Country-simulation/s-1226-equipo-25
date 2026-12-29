import type { Metadata } from "next";
import { Ejemplos } from "@/modules/financial-analysis/ui/Examples";

export const metadata: Metadata = { title: "Ejemplos | Finance AI" };

export default function PaginaEjemplos() {
  return <Ejemplos />;
}
