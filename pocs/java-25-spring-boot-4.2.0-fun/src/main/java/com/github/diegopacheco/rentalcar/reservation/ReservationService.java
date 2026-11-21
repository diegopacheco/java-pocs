package com.github.diegopacheco.rentalcar.reservation;

import com.github.diegopacheco.rentalcar.car.Car;
import com.github.diegopacheco.rentalcar.car.CarService;
import com.github.diegopacheco.rentalcar.common.ConflictException;
import com.github.diegopacheco.rentalcar.common.NotFoundException;
import com.github.diegopacheco.rentalcar.logging.AppLogger;
import com.github.diegopacheco.rentalcar.period.RentalPeriod;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ReservationService {

    private static final AppLogger log = AppLogger.of(ReservationService.class);

    private final ReservationRepository repository;
    private final CarService cars;
    private final ReentrantLock bookingLock = new ReentrantLock();

    public ReservationService(ReservationRepository repository, CarService cars) {
        this.repository = repository;
        this.cars = cars;
    }

    public Quote quote(long carId, RentalPeriod period) {
        return Pricing.quote(cars.get(carId).dailyRateCents(), period);
    }

    public BookedReservation book(BookingCommand command) {
        Car car = cars.get(command.carId());
        Quote quote = Pricing.quote(car.dailyRateCents(), command.period());
        bookingLock.lock();
        try {
            if (!cars.isAvailable(car.id(), command.period())) {
                throw new ConflictException(car.make() + " " + car.model() + " is already booked for those dates");
            }
            Reservation saved = repository.save(new Reservation(null, car.id(), command.customerName(),
                    command.customerEmail(), command.period().pickupDate(), command.period().returnDate(),
                    quote.totalCents(), ReservationStatus.CONFIRMED));
            log.info("reservation booked", Map.of("reservationId", saved.id(), "carId", car.id(), "totalCents", saved.totalCents()));
            return new BookedReservation(saved, car);
        } finally {
            bookingLock.unlock();
        }
    }

    public List<BookedReservation> list() {
        List<Reservation> reservations = repository.findAllByOrderByIdDesc();
        Map<Long, Car> carsById = cars.byIds(reservations.stream().map(Reservation::carId).distinct().toList()).stream()
                .collect(Collectors.toMap(Car::id, Function.identity()));
        return reservations.stream().map(r -> new BookedReservation(r, carsById.get(r.carId()))).toList();
    }

    public BookedReservation cancel(long id) {
        Reservation reservation = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("reservation " + id + " not found"));
        Reservation cancelled = repository.save(reservation.cancel());
        log.info("reservation cancelled", Map.of("reservationId", id));
        return new BookedReservation(cancelled, cars.get(cancelled.carId()));
    }
}
