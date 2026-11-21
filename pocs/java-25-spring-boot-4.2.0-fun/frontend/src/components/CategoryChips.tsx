import { titleCase } from "../format.ts";
import { CATEGORIES, type Category } from "../types.ts";

interface CategoryChipsProps {
  readonly selected: Category | null;
  readonly onSelect: (category: Category | null) => void;
}

export function CategoryChips({ selected, onSelect }: CategoryChipsProps) {
  return (
    <div className="chips" role="group" aria-label="Category">
      <button className={selected === null ? "chip active" : "chip"} onClick={() => onSelect(null)}>
        All cars
      </button>
      {CATEGORIES.map((category) => (
        <button
          key={category}
          className={selected === category ? "chip active" : "chip"}
          onClick={() => onSelect(category)}
        >
          {category === "SUV" ? "SUV" : titleCase(category)}
        </button>
      ))}
    </div>
  );
}
