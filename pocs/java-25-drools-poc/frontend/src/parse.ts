import { ApiError } from "./http";

export type Json = Readonly<Record<string, unknown>>;

function invalid(what: string): never {
  throw new ApiError(422, `invalid payload: ${what}`);
}

export function object(raw: unknown, what: string): Json {
  if (typeof raw !== "object" || raw === null || Array.isArray(raw)) return invalid(what);
  return Object.fromEntries(Object.entries(raw));
}

export function array(raw: unknown, what: string): readonly unknown[] {
  if (!Array.isArray(raw)) return invalid(what);
  return raw;
}

export function string(o: Json, key: string): string {
  const value = o[key];
  return typeof value === "string" ? value : invalid(key);
}

export function number(o: Json, key: string): number {
  const value = o[key];
  return typeof value === "number" ? value : invalid(key);
}

export function oneOf<T extends string>(allowed: readonly T[], value: unknown, what: string): T {
  const match = allowed.find((a) => a === value);
  return match ?? invalid(what);
}

export function strings(o: Json, key: string): readonly string[] {
  return array(o[key], key).map((v) => (typeof v === "string" ? v : invalid(key)));
}
