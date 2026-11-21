package com.github.diegopacheco.rentalcar.reservation;

import com.github.diegopacheco.rentalcar.period.RentalPeriodParser;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ReservationController {

    private final ReservationService service;
    private final RentalPeriodParser periods;

    public ReservationController(ReservationService service, RentalPeriodParser periods) {
        this.service = service;
        this.periods = periods;
    }

    @GetMapping("/quote")
    public Quote quote(
            @RequestParam long carId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate pickupDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate returnDate) {
        return service.quote(carId, periods.upcoming(pickupDate, returnDate));
    }

    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse book(@Valid @RequestBody CreateReservationRequest request) {
        BookingCommand command = new BookingCommand(request.carId(), request.customerName().strip(),
                request.customerEmail().strip(), periods.upcoming(request.pickupDate(), request.returnDate()));
        return ReservationResponse.from(service.book(command));
    }

    @GetMapping("/reservations")
    public List<ReservationResponse> list() {
        return service.list().stream().map(ReservationResponse::from).toList();
    }

    @PostMapping("/reservations/{id}/cancel")
    public ReservationResponse cancel(@PathVariable long id) {
        return ReservationResponse.from(service.cancel(id));
    }
}
