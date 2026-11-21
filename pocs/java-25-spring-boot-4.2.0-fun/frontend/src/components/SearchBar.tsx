import { addDays, nightsBetween } from "../format.ts";
import type { Trip } from "../types.ts";

interface SearchBarProps {
  readonly trip: Trip;
  readonly today: string;
  readonly onChange: (trip: Trip) => void;
}

export function SearchBar({ trip, today, onChange }: SearchBarProps) {
  const nights = nightsBetween(trip);
  return (
    <div className="search">
      <label className="field">
        <span>Pick-up</span>
        <input
          type="date"
          min={today}
          value={trip.pickupDate}
          onChange={(e) => {
            const pickupDate = e.target.value;
            const returnDate = trip.returnDate > pickupDate ? trip.returnDate : addDays(pickupDate, 1);
            onChange({ pickupDate, returnDate });
          }}
        />
      </label>
      <span className="search-arrow" aria-hidden="true">&rarr;</span>
      <label className="field">
        <span>Return</span>
        <input
          type="date"
          min={addDays(trip.pickupDate, 1)}
          max={addDays(trip.pickupDate, 30)}
          value={trip.returnDate}
          onChange={(e) => onChange({ ...trip, returnDate: e.target.value })}
        />
      </label>
      <div className="search-nights">
        <strong>{nights > 0 ? nights : "-"}</strong>
        <span>{nights === 1 ? "day" : "days"}</span>
      </div>
    </div>
  );
}
