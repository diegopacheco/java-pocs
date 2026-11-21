import { useEffect, useState } from "react";
import { fetchFleet } from "../api.ts";
import { isValidTrip, nightsBetween } from "../format.ts";
import type { Car, Category, Trip } from "../types.ts";
import { CarCard } from "./CarCard.tsx";
import { CategoryChips } from "./CategoryChips.tsx";
import { SearchBar } from "./SearchBar.tsx";

interface FleetProps {
  readonly trip: Trip;
  readonly today: string;
  readonly refreshKey: number;
  readonly onTrip: (trip: Trip) => void;
  readonly onSelect: (car: Car) => void;
}

export function Fleet({ trip, today, refreshKey, onTrip, onSelect }: FleetProps) {
  const [category, setCategory] = useState<Category | null>(null);
  const [cars, setCars] = useState<Car[] | null>(null);
  const [error, setError] = useState<string | null>(null);
  const valid = isValidTrip(trip, today);

  useEffect(() => {
    if (!valid) return;
    setError(null);
    fetchFleet(trip, category).then(setCars, (e: Error) => setError(e.message));
  }, [trip, category, valid, refreshKey]);

  return (
    <>
      <section className="hero">
        <div className="hero-copy">
          <p className="eyebrow">Hand-picked cars, honest prices</p>
          <h1>
            The keys to <em>wherever</em> you're going next.
          </h1>
          <p className="lede">
            Choose your dates, pick a car you'll actually enjoy driving, and pay one clear price. Rent a week or
            longer and we take 10% off.
          </p>
        </div>
        <SearchBar trip={trip} today={today} onChange={onTrip} />
      </section>

      <section className="fleet">
        <div className="fleet-head">
          <h2>
            {cars ? cars.length : "-"} cars available <span className="muted">for your dates</span>
          </h2>
          <CategoryChips selected={category} onSelect={setCategory} />
        </div>
        {!valid && <p className="error">Choose a pick-up date from today on and a return within 30 days.</p>}
        {error && <p className="error">{error}</p>}
        {valid && cars && cars.length === 0 && (
          <div className="empty">Every car in this class is out on the road for those dates. Try other days.</div>
        )}
        <div className="grid">
          {cars?.map((car) => (
            <CarCard key={car.id} car={car} nights={nightsBetween(trip)} onSelect={onSelect} />
          ))}
        </div>
      </section>
    </>
  );
}
