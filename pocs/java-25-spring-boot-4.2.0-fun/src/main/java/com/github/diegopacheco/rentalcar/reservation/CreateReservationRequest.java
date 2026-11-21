package com.github.diegopacheco.rentalcar.reservation;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateReservationRequest(
        @NotNull Long carId,
        @NotBlank @Size(max = 80) String customerName,
        @NotBlank @Email @Size(max = 120) String customerEmail,
        @NotNull LocalDate pickupDate,
        @NotNull LocalDate returnDate) {}
