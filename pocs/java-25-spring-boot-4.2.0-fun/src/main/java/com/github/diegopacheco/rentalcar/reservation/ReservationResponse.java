package com.github.diegopacheco.rentalcar.reservation;

import com.github.diegopacheco.rentalcar.car.CarResponse;
import java.time.LocalDate;

public record ReservationResponse(
        long id,
        CarResponse car,
        String customerName,
        String customerEmail,
        LocalDate pickupDate,
        LocalDate returnDate,
        long totalCents,
        ReservationStatus status) {

    public static ReservationResponse from(BookedReservation booked) {
        Reservation r = booked.reservation();
        return new ReservationResponse(r.id(), CarResponse.from(booked.car()), r.customerName(), r.customerEmail(),
                r.pickupDate(), r.returnDate(), r.totalCents(), r.status());
    }
}
