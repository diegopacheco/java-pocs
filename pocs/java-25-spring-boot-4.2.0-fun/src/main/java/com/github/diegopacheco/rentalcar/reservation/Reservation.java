package com.github.diegopacheco.rentalcar.reservation;

import com.github.diegopacheco.rentalcar.common.ConflictException;
import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("reservation")
public record Reservation(
        @Id Long id,
        long carId,
        String customerName,
        String customerEmail,
        LocalDate pickupDate,
        LocalDate returnDate,
        long totalCents,
        ReservationStatus status) {

    public Reservation cancel() {
        if (status == ReservationStatus.CANCELLED) {
            throw new ConflictException("reservation " + id + " is already cancelled");
        }
        return new Reservation(id, carId, customerName, customerEmail, pickupDate, returnDate, totalCents,
                ReservationStatus.CANCELLED);
    }
}
