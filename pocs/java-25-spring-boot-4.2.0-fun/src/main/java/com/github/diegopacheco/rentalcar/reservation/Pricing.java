package com.github.diegopacheco.rentalcar.reservation;

import com.github.diegopacheco.rentalcar.period.RentalPeriod;

public final class Pricing {

    public static final int WEEKLY_DAYS = 7;
    public static final int WEEKLY_DISCOUNT_PERCENT = 10;

    private Pricing() {}

    public static Quote quote(long dailyRateCents, RentalPeriod period) {
        long days = period.days();
        long subtotal = dailyRateCents * days;
        long discount = days >= WEEKLY_DAYS ? subtotal * WEEKLY_DISCOUNT_PERCENT / 100 : 0;
        return new Quote(days, dailyRateCents, subtotal, discount, subtotal - discount);
    }
}
