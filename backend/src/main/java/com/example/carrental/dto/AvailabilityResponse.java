package com.example.carrental.dto;

import com.example.carrental.model.AvailabilityResult;
import com.example.carrental.model.CarType;

import java.time.LocalDateTime;

public record AvailabilityResponse(
        CarType carType,
        boolean available,
        int availableCount,
        LocalDateTime start,
        LocalDateTime end) {

    public static AvailabilityResponse from(AvailabilityResult result) {
        return new AvailabilityResponse(
                result.carType(),
                result.available(),
                result.availableCount(),
                result.start(),
                result.end());
    }
}
