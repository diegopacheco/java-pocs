import type { Category } from "../types.ts";

type Silhouette = "sedan" | "suv" | "convertible";

const SILHOUETTES: Record<Category, Silhouette> = {
  ECONOMY: "sedan",
  COMPACT: "sedan",
  LUXURY: "sedan",
  ELECTRIC: "sedan",
  SUV: "suv",
  CONVERTIBLE: "convertible",
};

const BODY: Record<Silhouette, string> = {
  sedan:
    "M18,98 C18,86 28,79 46,76 L98,69 C114,52 134,41 162,40 L204,40 C228,40 246,52 264,68 L292,73 C303,75 307,84 307,94 L307,104 C307,108 304,110 300,110 L266,110 A26,26 0 0 0 214,110 L108,110 A26,26 0 0 0 56,110 L24,110 C20,110 18,106 18,98 Z",
  suv:
    "M16,96 C16,82 22,74 38,71 L78,66 C88,46 100,30 124,28 L228,28 C246,28 258,40 270,62 L294,68 C304,71 308,80 308,92 L308,104 C308,108 305,110 301,110 L268,110 A28,28 0 0 0 212,110 L110,110 A28,28 0 0 0 54,110 L22,110 C18,110 16,106 16,96 Z",
  convertible:
    "M18,98 C18,88 26,82 44,80 L118,74 L150,56 L156,58 L136,74 L272,72 L294,76 C304,78 307,86 307,95 L307,104 C307,108 304,110 300,110 L266,110 A26,26 0 0 0 214,110 L108,110 A26,26 0 0 0 56,110 L24,110 C20,110 18,106 18,98 Z",
};

const GLASS: Record<Silhouette, string> = {
  sedan: "M110,70 C124,56 140,48 162,48 L200,48 C220,48 234,57 250,69 Z",
  suv: "M92,64 C100,48 110,37 128,36 L222,36 C236,36 246,46 256,62 Z",
  convertible: "M146,62 L152,63 L140,72 L130,72 Z",
};

const PILLAR: Record<Silhouette, string> = {
  sedan: "M180,48 L182,70",
  suv: "M174,36 L176,64 M222,36 L226,63",
  convertible: "",
};

export function CarArt({ category, color }: { category: Category; color: string }) {
  const shape = SILHOUETTES[category];
  return (
    <svg className="car-art" viewBox="0 0 324 140" role="img" aria-hidden="true">
      <ellipse cx="162" cy="124" rx="140" ry="8" fill="rgba(20,22,28,0.16)" />
      <path d={BODY[shape]} fill={color} stroke="rgba(20,22,28,0.28)" strokeWidth="1.5" />
      <path d={GLASS[shape]} fill="rgba(24,32,44,0.78)" />
      {PILLAR[shape] && <path d={PILLAR[shape]} stroke={color} strokeWidth="5" />}
      <path d="M40,88 L290,86" stroke="rgba(255,255,255,0.35)" strokeWidth="2" strokeLinecap="round" />
      <rect x="292" y="82" width="12" height="6" rx="3" fill="#ffe3a3" />
      <rect x="20" y="86" width="9" height="6" rx="3" fill="#e0483a" />
      {[82, 240].map((cx) => (
        <g key={cx}>
          <circle cx={cx} cy="110" r="21" fill="#1a1c21" />
          <circle cx={cx} cy="110" r="11" fill="#c9ccd2" />
          <circle cx={cx} cy="110" r="4" fill="#5d626b" />
        </g>
      ))}
    </svg>
  );
}
