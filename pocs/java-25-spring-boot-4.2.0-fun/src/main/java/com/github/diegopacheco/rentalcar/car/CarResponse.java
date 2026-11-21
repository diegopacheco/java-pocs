package com.github.diegopacheco.rentalcar.car;

public record CarResponse(
        long id,
        String make,
        String model,
        int year,
        CarCategory category,
        int seats,
        Transmission transmission,
        Fuel fuel,
        long dailyRateCents,
        String color,
        String tagline) {

    public static CarResponse from(Car car) {
        return new CarResponse(car.id(), car.make(), car.model(), car.modelYear(), car.category(), car.seats(),
                car.transmission(), car.fuel(), car.dailyRateCents(), car.color(), car.tagline());
    }
}
