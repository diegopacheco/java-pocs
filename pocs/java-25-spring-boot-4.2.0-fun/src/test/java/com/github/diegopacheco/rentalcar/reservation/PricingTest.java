package com.github.diegopacheco.rentalcar.reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.github.diegopacheco.rentalcar.period.RentalPeriod;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PricingTest {

    private static RentalPeriod days(int days) {
        LocalDate pickup = LocalDate.of(2030, 1, 10);
        return new RentalPeriod(pickup, pickup.plusDays(days));
    }

    @Test
    void sixDaysPayFullPriceBecauseTheWeeklyDiscountStartsAtSeven() {
        assertEquals(new Quote(6, 7900, 47400, 0, 47400), Pricing.quote(7900, days(6)));
    }

    @Test
    void sevenDaysGetTenPercentOff() {
        assertEquals(new Quote(7, 7900, 55300, 5530, 49770), Pricing.quote(7900, days(7)));
    }

    @Test
    void discountRoundsDownInCentsSoTheCustomerNeverPaysMoreThanTheSubtotal() {
        Quote quote = Pricing.quote(3333, days(7));
        assertEquals(23331, quote.subtotalCents());
        assertEquals(2333, quote.discountCents());
        assertEquals(20998, quote.totalCents());
    }
}
