package com.github.diegopacheco.rentalcar.reservation;

import com.github.diegopacheco.rentalcar.period.RentalPeriod;

public record BookingCommand(long carId, String customerName, String customerEmail, RentalPeriod period) {}
