package com.github.diegopacheco.rentalcar.car;

import com.github.diegopacheco.rentalcar.common.NotFoundException;
import com.github.diegopacheco.rentalcar.period.RentalPeriod;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class CarService {

    private final CarRepository repository;

    public CarService(CarRepository repository) {
        this.repository = repository;
    }

    public List<Car> fleet(Optional<CarCategory> category, Optional<RentalPeriod> period) {
        List<Car> cars = period
                .map(p -> repository.findAvailable(p.pickupDate(), p.returnDate()))
                .orElseGet(repository::findAllByOrderByDailyRateCentsAsc);
        return category.map(c -> cars.stream().filter(car -> car.category() == c).toList()).orElse(cars);
    }

    public Car get(long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("car " + id + " not found"));
    }

    public List<Car> byIds(List<Long> ids) {
        return repository.findAllById(ids);
    }

    public boolean isAvailable(long carId, RentalPeriod period) {
        return repository.findAvailable(period.pickupDate(), period.returnDate()).stream()
                .anyMatch(car -> car.id() == carId);
    }
}
