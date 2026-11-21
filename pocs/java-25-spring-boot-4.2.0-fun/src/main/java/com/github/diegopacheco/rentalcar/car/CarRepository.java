package com.github.diegopacheco.rentalcar.car;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;

public interface CarRepository extends ListCrudRepository<Car, Long> {

    List<Car> findAllByOrderByDailyRateCentsAsc();

    @Query("""
            select c.*
            from car c
            where not exists (
                select 1 from reservation r
                where r.car_id = c.id
                  and r.status = 'CONFIRMED'
                  and r.pickup_date < :returnDate
                  and r.return_date > :pickupDate
            )
            order by c.daily_rate_cents
            """)
    List<Car> findAvailable(LocalDate pickupDate, LocalDate returnDate);
}
