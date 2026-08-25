package com.gridnine.testing;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        List<Flight> flights = FlightBuilder.createFlights();

        FlightService flightService = new FlightService();

        printResult(
                "1. Вылет до текущего момента",
                flightService.filter(
                        flights,
                        FlightFilters.departureBeforeNow()
                )
        );

        printResult(
                "2. Прилёт раньше вылета",
                flightService.filter(
                        flights,
                        FlightFilters.arrivalBeforeDeparture()
                )
        );

        printResult(
                "3. Время на земле больше двух часов",
                flightService.filter(
                        flights,
                        FlightFilters.groundTimeMoreThanTwoHours()
                )
        );
    }

    private static void printResult(
            String title,
            List<Flight> flights
    ) {
        System.out.println();
        System.out.println(title);
        System.out.println("--------------------------------");

        flights.forEach(System.out::println);
    }
}