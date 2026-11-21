package com.github.diegopacheco.rentalcar.reservation;

import java.util.List;
import org.springframework.data.repository.ListCrudRepository;

public interface ReservationRepository extends ListCrudRepository<Reservation, Long> {

    List<Reservation> findAllByOrderByIdDesc();
}
