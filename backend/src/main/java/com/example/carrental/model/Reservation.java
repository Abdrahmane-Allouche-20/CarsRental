package com.example.carrental.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record Reservation(
        UUID id,
        CarType carType,
        LocalDateTime start,
        LocalDateTime end) {

    public Reservation {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(carType, "car type must not be null");
        Objects.requireNonNull(start, "start must not be null");
        Objects.requireNonNull(end, "end must not be null");
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("Reservation end must be after its start");
        }
    }
}
