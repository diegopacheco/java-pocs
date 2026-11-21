package com.github.diegopacheco.rentalcar.reservation;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class ReservationApiTest {

    private static final long RAV4 = 5;

    @Autowired
    private WebTestClient client;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) throws Exception {
        Path db = Files.createTempDirectory("rental-test").resolve("rental.db");
        registry.add("RENTAL_DB", db::toString);
    }

    @TestConfiguration
    static class FixedClock {
        @Bean
        @Primary
        Clock testClock() {
            return Clock.fixed(LocalDate.of(2030, 1, 10).atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        }
    }

    private WebTestClient.ResponseSpec book(long carId, String pickup, String ret) {
        return client.post().uri("/api/reservations")
                .bodyValue(Map.of("carId", carId, "customerName", "Ana Driver", "customerEmail", "ana@mail.com",
                        "pickupDate", pickup, "returnDate", ret))
                .exchange();
    }

    private List<Long> availableCarIds(String pickup, String ret) {
        return client.get().uri("/api/cars?pickupDate={p}&returnDate={r}", pickup, ret).exchange()
                .expectStatus().isOk()
                .expectBodyList(Map.class).returnResult().getResponseBody().stream()
                .map(car -> ((Number) car.get("id")).longValue())
                .toList();
    }

    @Test
    void bookingBlocksOverlappingDatesUntilItIsCancelled() {
        long id = ((Number) book(RAV4, "2030-02-01", "2030-02-08").expectStatus().isCreated()
                .expectBody(Map.class).returnResult().getResponseBody().get("id")).longValue();

        book(RAV4, "2030-02-05", "2030-02-06").expectStatus().isEqualTo(HttpStatus.CONFLICT);
        assertThat(availableCarIds("2030-02-03", "2030-02-04")).doesNotContain(RAV4);

        client.post().uri("/api/reservations/{id}/cancel", id).exchange().expectStatus().isOk()
                .expectBody().jsonPath("$.status").isEqualTo("CANCELLED");
        client.post().uri("/api/reservations/{id}/cancel", id).exchange().expectStatus().isEqualTo(HttpStatus.CONFLICT);

        assertThat(availableCarIds("2030-02-03", "2030-02-04")).contains(RAV4);
        book(RAV4, "2030-02-05", "2030-02-06").expectStatus().isCreated();
    }

    @Test
    void returnDayFreesTheCarForTheNextPickup() {
        book(4, "2030-03-01", "2030-03-04").expectStatus().isCreated();
        book(4, "2030-03-04", "2030-03-06").expectStatus().isCreated();
        book(4, "2030-02-27", "2030-03-01").expectStatus().isCreated();
    }

    @Test
    void storedTotalIncludesTheWeeklyDiscount() {
        book(1, "2030-04-01", "2030-04-08").expectStatus().isCreated()
                .expectBody().jsonPath("$.totalCents").isEqualTo(24570);
    }

    @Test
    void rejectsPastPickupAndInvalidCustomerData() {
        book(1, "2030-01-09", "2030-01-12").expectStatus().isBadRequest()
                .expectBody().jsonPath("$.detail").isEqualTo("pickup date cannot be in the past");
        client.post().uri("/api/reservations")
                .bodyValue(Map.of("carId", 1, "customerName", "", "customerEmail", "nope",
                        "pickupDate", "2030-05-01", "returnDate", "2030-05-02"))
                .exchange().expectStatus().isBadRequest();
    }

    @Test
    void unknownCarIsNotFound() {
        book(999, "2030-05-01", "2030-05-02").expectStatus().isNotFound();
    }

    @Test
    void echoesTheCorrelationIdSoCallsCanBeTracedInLogs() {
        client.get().uri("/api/cars").header("X-Correlation-Id", "trace-42").exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals("X-Correlation-Id", "trace-42");
    }

    @Test
    void servesTheReactAppFromTheSameNettyServer() {
        client.get().uri("/").exchange().expectStatus().isOk()
                .expectBody(String.class).value(html -> assertThat(html).contains("<div id=\"root\"></div>"));
    }
}
