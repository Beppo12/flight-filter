package com.gridnine.testing;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class FlightService {

    public List<Flight> filter(
            List<Flight> flights,
            Predicate<Flight> rule
    ) {
        return flights.stream()
                .filter(rule.negate())
                .collect(Collectors.toList());
    }
}