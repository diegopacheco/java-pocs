package com.github.diegopacheco.rentalcar.car;

import com.github.diegopacheco.rentalcar.period.RentalPeriodParser;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cars")
public class CarController {

    private final CarService service;
    private final RentalPeriodParser periods;

    public CarController(CarService service, RentalPeriodParser periods) {
        this.service = service;
        this.periods = periods;
    }

    @GetMapping
    public List<CarResponse> fleet(
            @RequestParam(required = false) CarCategory category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate pickupDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate returnDate) {
        return service.fleet(Optional.ofNullable(category), periods.optional(pickupDate, returnDate)).stream()
                .map(CarResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public CarResponse get(@PathVariable long id) {
        return CarResponse.from(service.get(id));
    }
}
