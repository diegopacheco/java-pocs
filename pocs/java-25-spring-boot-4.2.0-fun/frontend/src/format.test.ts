import { test } from "node:test";
import assert from "node:assert/strict";
import { addDays, isValidTrip, money, nightsBetween } from "./format.ts";

test("nights count calendar days so a trip across a month end is billed correctly", () => {
  assert.equal(nightsBetween({ pickupDate: "2026-11-28", returnDate: "2026-12-02" }), 4);
});

test("nights ignore daylight saving shifts so a week is always 7 billed days", () => {
  assert.equal(nightsBetween({ pickupDate: "2026-03-05", returnDate: "2026-03-12" }), 7);
  assert.equal(nightsBetween({ pickupDate: "2026-10-29", returnDate: "2026-11-05" }), 7);
});

test("adding days rolls over months and years for the default search window", () => {
  assert.equal(addDays("2026-12-30", 3), "2027-01-02");
});

test("money renders cents exactly without floating point drift", () => {
  assert.equal(money(56880), "$568.80");
  assert.equal(money(3900), "$39");
  assert.equal(money(1234505), "$12,345.05");
});

test("a trip is only searchable when it starts today or later and lasts 1 to 30 nights", () => {
  const today = "2026-11-20";
  assert.equal(isValidTrip({ pickupDate: "2026-11-20", returnDate: "2026-11-21" }, today), true);
  assert.equal(isValidTrip({ pickupDate: "2026-11-19", returnDate: "2026-11-21" }, today), false);
  assert.equal(isValidTrip({ pickupDate: "2026-11-21", returnDate: "2026-11-21" }, today), false);
  assert.equal(isValidTrip({ pickupDate: "2026-11-21", returnDate: "2026-12-22" }, today), false);
});
