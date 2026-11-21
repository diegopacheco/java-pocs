package com.github.diegopacheco.rentalcar.reservation;

public record Quote(long days, long dailyRateCents, long subtotalCents, long discountCents, long totalCents) {}
