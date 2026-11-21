import { request } from "./http.ts";
import type { Booking, Car, Category, Quote, Reservation, Trip } from "./types.ts";

export function fetchFleet(trip: Trip, category: Category | null): Promise<Car[]> {
  const params = new URLSearchParams({ pickupDate: trip.pickupDate, returnDate: trip.returnDate });
  if (category) params.set("category", category);
  return request<Car[]>(`/api/cars?${params}`);
}

export function fetchQuote(carId: number, trip: Trip): Promise<Quote> {
  const params = new URLSearchParams({ carId: String(carId), pickupDate: trip.pickupDate, returnDate: trip.returnDate });
  return request<Quote>(`/api/quote?${params}`);
}

export function bookCar(booking: Booking): Promise<Reservation> {
  return request<Reservation>("/api/reservations", { method: "POST", body: JSON.stringify(booking) });
}

export function fetchReservations(): Promise<Reservation[]> {
  return request<Reservation[]>("/api/reservations");
}

export function cancelReservation(id: number): Promise<Reservation> {
  return request<Reservation>(`/api/reservations/${id}/cancel`, { method: "POST" });
}
