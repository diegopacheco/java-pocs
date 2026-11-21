package com.github.diegopacheco.rentalcar.period;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.github.diegopacheco.rentalcar.common.InvalidRequestException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class RentalPeriodTest {

    private final RentalPeriodParser parser = new RentalPeriodParser(
            Clock.fixed(LocalDate.of(2030, 1, 10).atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC));

    @Test
    void billsOneDayPerCalendarDayAcrossMonthEnd() {
        assertEquals(4, new RentalPeriod(LocalDate.of(2030, 1, 29), LocalDate.of(2030, 2, 2)).days());
    }

    @Test
    void rejectsSameDayReturnBecauseNothingCanBeBilled() {
        assertThrows(InvalidRequestException.class,
                () -> new RentalPeriod(LocalDate.of(2030, 1, 12), LocalDate.of(2030, 1, 12)));
    }

    @Test
    void rejectsRentalsLongerThanThirtyDaysToKeepCarsRotating() {
        assertEquals(30, new RentalPeriod(LocalDate.of(2030, 1, 12), LocalDate.of(2030, 2, 11)).days());
        assertThrows(InvalidRequestException.class,
                () -> new RentalPeriod(LocalDate.of(2030, 1, 12), LocalDate.of(2030, 2, 12)));
    }

    @Test
    void rejectsPickupInThePastButAllowsToday() {
        assertThrows(InvalidRequestException.class,
                () -> parser.upcoming(LocalDate.of(2030, 1, 9), LocalDate.of(2030, 1, 12)));
        assertEquals(2, parser.upcoming(LocalDate.of(2030, 1, 10), LocalDate.of(2030, 1, 12)).days());
    }

    @Test
    void searchWithoutDatesMeansNoAvailabilityFilterButHalfAPeriodIsAnError() {
        assertEquals(Optional.empty(), parser.optional(null, null));
        assertThrows(InvalidRequestException.class, () -> parser.optional(LocalDate.of(2030, 1, 12), null));
    }
}
