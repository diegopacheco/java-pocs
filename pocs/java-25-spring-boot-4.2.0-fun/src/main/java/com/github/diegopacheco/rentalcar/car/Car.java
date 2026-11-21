package com.github.diegopacheco.rentalcar.car;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("car")
public record Car(
        @Id Long id,
        String make,
        String model,
        int modelYear,
        CarCategory category,
        int seats,
        Transmission transmission,
        Fuel fuel,
        long dailyRateCents,
        String color,
        String tagline) {}
