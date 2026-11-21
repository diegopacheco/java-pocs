import type { CSSProperties } from "react";
import { money, titleCase } from "../format.ts";
import type { Car } from "../types.ts";
import { CarArt } from "./CarArt.tsx";

interface CarCardProps {
  readonly car: Car;
  readonly nights: number;
  readonly onSelect: (car: Car) => void;
}

export function CarCard({ car, nights, onSelect }: CarCardProps) {
  return (
    <article className="card" style={{ "--tint": car.color } as CSSProperties}>
      <div className="card-stage">
        <span className="card-category">{car.category === "SUV" ? "SUV" : titleCase(car.category)}</span>
        <CarArt category={car.category} color={car.color} />
      </div>
      <div className="card-body">
        <div className="card-title">
          <h3>
            {car.make} <em>{car.model}</em>
          </h3>
          <span className="card-year">{car.year}</span>
        </div>
        <p className="card-tagline">{car.tagline}</p>
        <ul className="specs">
          <li>{car.seats} seats</li>
          <li>{titleCase(car.transmission)}</li>
          <li>{titleCase(car.fuel)}</li>
        </ul>
        <div className="card-footer">
          <div className="price">
            <strong>{money(car.dailyRateCents)}</strong>
            <span>/ day</span>
            {nights > 0 && <small>{money(car.dailyRateCents * nights)} before discounts</small>}
          </div>
          <button className="button" onClick={() => onSelect(car)}>
            Reserve
          </button>
        </div>
      </div>
    </article>
  );
}
