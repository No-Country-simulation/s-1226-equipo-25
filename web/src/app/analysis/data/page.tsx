import type { Metadata } from "next";
import { PasoDatos } from "@/modules/financial-analysis/ui/DataStep";

export const metadata: Metadata = { title: "Tus datos | Finance AI" };

export default function PaginaDatos() {
  return <PasoDatos />;
}
