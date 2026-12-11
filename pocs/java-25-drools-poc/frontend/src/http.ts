import { config } from "./config";
import { CORRELATION_HEADER, currentCorrelationId, logger } from "./logger";

export class ApiError extends Error {
  constructor(
    readonly status: number,
    message: string,
    readonly fields: Readonly<Record<string, string>> = {},
  ) {
    super(message);
  }
}

function problemOf(status: number, raw: unknown): ApiError {
  if (typeof raw === "object" && raw !== null && "detail" in raw && typeof raw.detail === "string") {
    const fields: Record<string, string> = {};
    if ("fields" in raw && typeof raw.fields === "object" && raw.fields !== null) {
      for (const [key, value] of Object.entries(raw.fields)) {
        if (typeof value === "string") fields[key] = value;
      }
    }
    return new ApiError(status, raw.detail, fields);
  }
  return new ApiError(status, `Request failed with status ${status}`);
}

async function request<T>(path: string, parse: (raw: unknown) => T, init?: RequestInit): Promise<T> {
  const res = await fetch(`${config.apiUrl}${path}`, {
    ...init,
    headers: { "Content-Type": "application/json", [CORRELATION_HEADER]: currentCorrelationId(), ...init?.headers },
  });
  const body: unknown = await res.json().catch(() => null);
  if (!res.ok) {
    const error = problemOf(res.status, body);
    logger.error("api call failed", { path, status: res.status, message: error.message });
    throw error;
  }
  return parse(body);
}

export const http = {
  get: <T>(path: string, parse: (raw: unknown) => T) => request(path, parse),
  post: <T>(path: string, body: unknown, parse: (raw: unknown) => T) =>
    request(path, parse, { method: "POST", body: JSON.stringify(body) }),
};
