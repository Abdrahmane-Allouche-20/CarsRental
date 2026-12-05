package com.example.carrental.model;

import java.time.LocalDateTime;

public record AvailabilityResult(
        CarType carType,
        LocalDateTime start,
        LocalDateTime end,
        int availableCount) {

    public boolean available() {
        return availableCount > 0;
    }
}
