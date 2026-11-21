export const CATEGORIES = ["ECONOMY", "COMPACT", "SUV", "ELECTRIC", "LUXURY", "CONVERTIBLE"] as const;

export type Category = (typeof CATEGORIES)[number];
export type Transmission = "AUTOMATIC" | "MANUAL";
export type Fuel = "GASOLINE" | "HYBRID" | "ELECTRIC";
export type ReservationStatus = "CONFIRMED" | "CANCELLED";

export interface Car {
  readonly id: number;
  readonly make: string;
  readonly model: string;
  readonly year: number;
  readonly category: Category;
  readonly seats: number;
  readonly transmission: Transmission;
  readonly fuel: Fuel;
  readonly dailyRateCents: number;
  readonly color: string;
  readonly tagline: string;
}

export interface Quote {
  readonly days: number;
  readonly dailyRateCents: number;
  readonly subtotalCents: number;
  readonly discountCents: number;
  readonly totalCents: number;
}

export interface Reservation {
  readonly id: number;
  readonly car: Car;
  readonly customerName: string;
  readonly customerEmail: string;
  readonly pickupDate: string;
  readonly returnDate: string;
  readonly totalCents: number;
  readonly status: ReservationStatus;
}

export interface Trip {
  readonly pickupDate: string;
  readonly returnDate: string;
}

export interface Booking extends Trip {
  readonly carId: number;
  readonly customerName: string;
  readonly customerEmail: string;
}
