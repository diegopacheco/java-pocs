package com.github.diegopacheco.rentalcar.common;

public abstract class RentalException extends RuntimeException {

    protected RentalException(String message) {
        super(message);
    }
}
