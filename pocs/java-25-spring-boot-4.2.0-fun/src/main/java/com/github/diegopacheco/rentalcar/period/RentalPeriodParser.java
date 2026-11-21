package com.github.diegopacheco.rentalcar.period;

import com.github.diegopacheco.rentalcar.common.InvalidRequestException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class RentalPeriodParser {

    private final Clock clock;

    public RentalPeriodParser(Clock clock) {
        this.clock = clock;
    }

    public RentalPeriod upcoming(LocalDate pickupDate, LocalDate returnDate) {
        RentalPeriod period = new RentalPeriod(pickupDate, returnDate);
        if (period.pickupDate().isBefore(LocalDate.now(clock))) {
            throw new InvalidRequestException("pickup date cannot be in the past");
        }
        return period;
    }

    public Optional<RentalPeriod> optional(LocalDate pickupDate, LocalDate returnDate) {
        if (pickupDate == null && returnDate == null) {
            return Optional.empty();
        }
        return Optional.of(upcoming(pickupDate, returnDate));
    }
}
