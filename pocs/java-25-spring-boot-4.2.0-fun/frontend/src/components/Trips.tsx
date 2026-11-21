import { useEffect, useState } from "react";
import { cancelReservation, fetchReservations } from "../api.ts";
import { money, nightsBetween, shortDate } from "../format.ts";
import type { Reservation } from "../types.ts";
import { CarArt } from "./CarArt.tsx";

interface TripsProps {
  readonly refreshKey: number;
  readonly onChanged: () => void;
}

export function Trips({ refreshKey, onChanged }: TripsProps) {
  const [reservations, setReservations] = useState<Reservation[] | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchReservations().then(setReservations, (e: Error) => setError(e.message));
  }, [refreshKey]);

  async function cancel(id: number) {
    setError(null);
    try {
      await cancelReservation(id);
      onChanged();
    } catch (e) {
      setError((e as Error).message);
    }
  }

  return (
    <section className="trips">
      <p className="eyebrow">Your garage</p>
      <h1>
        My <em>trips</em>
      </h1>
      {error && <p className="error">{error}</p>}
      {reservations && reservations.length === 0 && (
        <div className="empty">No trips yet. Your next road trip is one click away in the fleet.</div>
      )}
      <ul className="trip-list">
        {reservations?.map((r) => (
          <li key={r.id} className={r.status === "CANCELLED" ? "trip cancelled" : "trip"}>
            <div className="trip-art" style={{ background: `color-mix(in oklab, ${r.car.color} 20%, #f3efe8)` }}>
              <CarArt category={r.car.category} color={r.car.color} />
            </div>
            <div className="trip-info">
              <span className="trip-code">#{String(r.id).padStart(5, "0")}</span>
              <h3>
                {r.car.make} <em>{r.car.model}</em>
              </h3>
              <p className="muted">
                {shortDate(r.pickupDate)} &rarr; {shortDate(r.returnDate)} &middot;{" "}
                {nightsBetween(r)} {nightsBetween(r) === 1 ? "day" : "days"} &middot; {r.customerName}
              </p>
            </div>
            <div className="trip-side">
              <strong>{money(r.totalCents)}</strong>
              <span className={r.status === "CONFIRMED" ? "pill ok" : "pill off"}>
                {r.status === "CONFIRMED" ? "Confirmed" : "Cancelled"}
              </span>
              {r.status === "CONFIRMED" && (
                <button className="link" onClick={() => cancel(r.id)}>
                  Cancel trip
                </button>
              )}
            </div>
          </li>
        ))}
      </ul>
    </section>
  );
}
