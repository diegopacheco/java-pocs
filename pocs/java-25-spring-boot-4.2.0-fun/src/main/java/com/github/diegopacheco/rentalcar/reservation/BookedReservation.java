package com.github.diegopacheco.rentalcar.reservation;

import com.github.diegopacheco.rentalcar.car.Car;

public record BookedReservation(Reservation reservation, Car car) {}
