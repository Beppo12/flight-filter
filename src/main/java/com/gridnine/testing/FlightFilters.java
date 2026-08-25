package com.gridnine.testing;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Predicate;

public final class FlightFilters {

    private FlightFilters() {
    }

    /**
     * Исключает перелёты, которые уже начались.
     */
    public static Predicate<Flight> departureBeforeNow() {
        LocalDateTime now = LocalDateTime.now();

        return flight -> flight.getSegments().stream()
                .anyMatch(segment -> segment.getDepartureDate().isBefore(now));
    }

    /**
     * Исключает перелёты, где дата прилёта раньше даты вылета.
     */
    public static Predicate<Flight> arrivalBeforeDeparture() {
        return flight -> flight.getSegments().stream()
                .anyMatch(segment ->
                        segment.getArrivalDate()
                                .isBefore(segment.getDepartureDate()));
    }

    /**
     * Исключает перелёты, у которых суммарное время нахождения
     * на земле между сегментами превышает 2 часа.
     */
    public static Predicate<Flight> groundTimeMoreThanTwoHours() {
        return flight -> {

            List<Segment> segments = flight.getSegments();

            long groundTimeMinutes = 0;

            for (int i = 0; i < segments.size() - 1; i++) {
                Segment current = segments.get(i);
                Segment next = segments.get(i + 1);

                groundTimeMinutes += java.time.Duration.between(
                        current.getArrivalDate(),
                        next.getDepartureDate()
                ).toMinutes();
            }

            return groundTimeMinutes > 120;
        };
    }
}