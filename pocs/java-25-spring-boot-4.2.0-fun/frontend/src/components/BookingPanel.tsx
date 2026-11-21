import { useEffect, useState, type FormEvent } from "react";
import { bookCar, fetchQuote } from "../api.ts";
import { money, shortDate, titleCase } from "../format.ts";
import type { Car, Quote, Reservation, Trip } from "../types.ts";
import { CarArt } from "./CarArt.tsx";

interface BookingPanelProps {
  readonly car: Car;
  readonly trip: Trip;
  readonly onClose: () => void;
  readonly onBooked: (reservation: Reservation) => void;
}

export function BookingPanel({ car, trip, onClose, onBooked }: BookingPanelProps) {
  const [quote, setQuote] = useState<Quote | null>(null);
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const [booked, setBooked] = useState<Reservation | null>(null);

  useEffect(() => {
    setQuote(null);
    fetchQuote(car.id, trip).then(setQuote, (e: Error) => setError(e.message));
  }, [car.id, trip]);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const reservation = await bookCar({ carId: car.id, customerName: name, customerEmail: email, ...trip });
      setBooked(reservation);
      onBooked(reservation);
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="overlay" onClick={onClose}>
      <aside className="panel" onClick={(e) => e.stopPropagation()} aria-label="Reserve car">
        <button className="panel-close" onClick={onClose} aria-label="Close">
          &times;
        </button>
        <div className="panel-stage" style={{ background: `color-mix(in oklab, ${car.color} 22%, #f3efe8)` }}>
          <CarArt category={car.category} color={car.color} />
        </div>
        <h2>
          {car.make} <em>{car.model}</em>
        </h2>
        <p className="muted">
          {car.year} &middot; {car.seats} seats &middot; {titleCase(car.transmission)} &middot; {titleCase(car.fuel)}
        </p>

        <div className="trip-line">
          <div>
            <span>Pick-up</span>
            <strong>{shortDate(trip.pickupDate)}</strong>
          </div>
          <div className="trip-line-bar" aria-hidden="true" />
          <div>
            <span>Return</span>
            <strong>{shortDate(trip.returnDate)}</strong>
          </div>
        </div>

        {quote && (
          <dl className="quote">
            <div>
              <dt>
                {money(quote.dailyRateCents)} &times; {quote.days} {quote.days === 1 ? "day" : "days"}
              </dt>
              <dd>{money(quote.subtotalCents)}</dd>
            </div>
            {quote.discountCents > 0 && (
              <div className="discount">
                <dt>Weekly discount</dt>
                <dd>&minus;{money(quote.discountCents)}</dd>
              </div>
            )}
            <div className="total">
              <dt>Total</dt>
              <dd>{money(quote.totalCents)}</dd>
            </div>
          </dl>
        )}
        {quote && quote.discountCents === 0 && <p className="hint">Rent 7 days or more and save 10%.</p>}

        {booked ? (
          <div className="confirmation">
            <strong>You are all set.</strong>
            <span>
              Reservation #{String(booked.id).padStart(5, "0")} is confirmed. See it under My trips.
            </span>
            <button className="button ghost" onClick={onClose}>
              Keep browsing
            </button>
          </div>
        ) : (
          <form className="form" onSubmit={submit}>
            <label className="field">
              <span>Full name</span>
              <input value={name} onChange={(e) => setName(e.target.value)} required maxLength={80} placeholder="Jane Rider" />
            </label>
            <label className="field">
              <span>Email</span>
              <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required maxLength={120} placeholder="jane@mail.com" />
            </label>
            {error && <p className="error">{error}</p>}
            <button className="button wide" disabled={busy || !quote}>
              {busy ? "Reserving..." : quote ? `Confirm for ${money(quote.totalCents)}` : "Calculating..."}
            </button>
          </form>
        )}
      </aside>
    </div>
  );
}
