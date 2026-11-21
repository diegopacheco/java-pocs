import type { Trip } from "./types.ts";

const DAY_MS = 86_400_000;

function toUtc(iso: string): number {
  const [year, month, day] = iso.split("-").map(Number);
  return Date.UTC(year, month - 1, day);
}

function toIso(utc: number): string {
  return new Date(utc).toISOString().slice(0, 10);
}

export function localIso(date: Date): string {
  return toIso(Date.UTC(date.getFullYear(), date.getMonth(), date.getDate()));
}

export function addDays(iso: string, days: number): string {
  return toIso(toUtc(iso) + days * DAY_MS);
}

export function nightsBetween(trip: Trip): number {
  return Math.round((toUtc(trip.returnDate) - toUtc(trip.pickupDate)) / DAY_MS);
}

export function isValidTrip(trip: Trip, today: string): boolean {
  return trip.pickupDate >= today && nightsBetween(trip) >= 1 && nightsBetween(trip) <= 30;
}

export function money(cents: number): string {
  const dollars = Math.trunc(cents / 100);
  const rest = Math.abs(cents % 100);
  const whole = dollars.toLocaleString("en-US");
  return rest === 0 ? `$${whole}` : `$${whole}.${String(rest).padStart(2, "0")}`;
}

export function shortDate(iso: string): string {
  return new Date(toUtc(iso)).toLocaleDateString("en-US", { month: "short", day: "numeric", timeZone: "UTC" });
}

export function titleCase(value: string): string {
  return value.charAt(0) + value.slice(1).toLowerCase();
}
