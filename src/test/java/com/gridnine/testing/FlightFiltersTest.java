package com.gridnine.testing;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightFiltersTest {

    private final FlightService flightService = new FlightService();

    @Test
    void shouldExcludeFlightsDepartingInThePast() {

        List<Flight> flights = FlightBuilder.createFlights();

        List<Flight> result = flightService.filter(
                flights,
                FlightFilters.departureBeforeNow()
        );

        // В исходном наборе 6 перелётов.
        // Один вылетает в прошлом.
        assertEquals(5, result.size());

        // В результате не должно быть перелётов,
        // у которых хотя бы один сегмент начинается в прошлом.
        assertTrue(result.stream()
                .allMatch(flight -> flight.getSegments().stream()
                        .allMatch(segment ->
                                !segment.getDepartureDate()
                                        .isBefore(LocalDateTime.now()))));
    }

    @Test
    void shouldExcludeFlightsWithArrivalBeforeDeparture() {

        List<Flight> flights = FlightBuilder.createFlights();

        List<Flight> result = flightService.filter(
                flights,
                FlightFilters.arrivalBeforeDeparture()
        );

        // Один перелёт содержит сегмент,
        // где прилёт происходит раньше вылета.
        assertEquals(5, result.size());

        // В каждом оставшемся сегменте
        // прилёт должен быть не раньше вылета.
        assertTrue(result.stream()
                .allMatch(flight -> flight.getSegments().stream()
                        .allMatch(segment ->
                                !segment.getArrivalDate()
                                        .isBefore(segment.getDepartureDate()))));
    }

    @Test
    void shouldExcludeFlightsWithGroundTimeMoreThanTwoHours() {

        List<Flight> flights = FlightBuilder.createFlights();

        List<Flight> result = flightService.filter(
                flights,
                FlightFilters.groundTimeMoreThanTwoHours()
        );

        // Два перелёта имеют суммарное время на земле больше 2 часов.
        assertEquals(4, result.size());

        // Проверяем, что у каждого оставшегося перелёта
        // суммарное время на земле не превышает 2 часа.
        assertTrue(result.stream()
                .allMatch(flight ->
                        getGroundTime(flight).toMinutes() <= 120));
    }

    private Duration getGroundTime(Flight flight) {

        List<Segment> segments = flight.getSegments();

        Duration groundTime = Duration.ZERO;

        for (int i = 0; i < segments.size() - 1; i++) {

            Segment current = segments.get(i);
            Segment next = segments.get(i + 1);

            groundTime = groundTime.plus(
                    Duration.between(
                            current.getArrivalDate(),
                            next.getDepartureDate()
                    )
            );
        }

        return groundTime;
    }
}