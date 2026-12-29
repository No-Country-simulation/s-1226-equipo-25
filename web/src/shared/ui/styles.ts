export const claseFoco =
  "focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-neutral-950";

const claseBoton = `inline-flex min-h-button items-center justify-center gap-2.5 rounded-pill border px-6 text-center text-texto font-medium transition-colors disabled:border-transparent disabled:bg-neutral-100 disabled:text-neutral-600 disabled:shadow-none ${claseFoco}`;

export const claseBotonPrimario = `${claseBoton} border-transparent bg-neutral-950 text-neutral-0 shadow-button enabled:hover:bg-neutral-800 enabled:active:bg-neutral-1000 [a]:hover:bg-neutral-800 [a]:active:bg-neutral-1000`;
export const claseBotonSecundario = `${claseBoton} border-neutral-400 bg-neutral-0 enabled:hover:bg-neutral-50 [a]:hover:bg-neutral-50`;

export const claseBotonCompacto = `inline-flex min-h-touch-min items-center justify-center rounded-pill border border-neutral-400 bg-neutral-0/80 px-6 transition-colors hover:bg-neutral-0 ${claseFoco}`;

export const claseBotonCircular = `flex size-touch-min items-center justify-center rounded-pill border border-neutral-200 bg-neutral-0/80 transition-colors hover:bg-neutral-0 ${claseFoco}`;

export const claseEnlace = `inline-flex min-h-touch-min items-center self-start underline underline-offset-2 ${claseFoco}`;

export const claseVolver = `inline-flex min-h-touch-min items-center gap-2 self-start rounded-pill border border-neutral-200 bg-neutral-0 px-4 text-sm transition-colors hover:bg-neutral-50 ${claseFoco}`;

export const claseChip = `inline-flex min-h-touch-min items-center gap-2 rounded-pill border border-neutral-200 bg-neutral-0 px-4 text-sm transition-colors hover:bg-neutral-50 disabled:opacity-40 ${claseFoco}`;

export const claseCampo =
  "h-field w-full rounded-field border border-neutral-400 bg-neutral-0 px-4 text-texto transition-colors placeholder:text-neutral-600 focus:border-neutral-950 focus:outline-none focus:ring-1 focus:ring-neutral-950 aria-invalid:border-risk aria-invalid:ring-1 aria-invalid:ring-risk";

export const claseTarjeta = "rounded-card bg-neutral-50 p-5";
