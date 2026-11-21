package com.github.diegopacheco.rentalcar.period;

import com.github.diegopacheco.rentalcar.common.InvalidRequestException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record RentalPeriod(LocalDate pickupDate, LocalDate returnDate) {

    public static final int MAX_DAYS = 30;

    public RentalPeriod {
        if (pickupDate == null || returnDate == null) {
            throw new InvalidRequestException("pickup and return dates are required");
        }
        if (!returnDate.isAfter(pickupDate)) {
            throw new InvalidRequestException("return date must be after pickup date");
        }
        if (ChronoUnit.DAYS.between(pickupDate, returnDate) > MAX_DAYS) {
            throw new InvalidRequestException("a rental can last at most " + MAX_DAYS + " days");
        }
    }

    public long days() {
        return ChronoUnit.DAYS.between(pickupDate, returnDate);
    }
}
