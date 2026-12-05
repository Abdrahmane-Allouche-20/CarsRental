package com.example.carrental.dto;

import com.example.carrental.model.CarType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record CreateReservationRequest(
        @NotNull(message = "Car type is required")
        CarType carType,
        @NotNull(message = "Start date and time are required")
        LocalDateTime start,
        @NotNull(message = "Rental days are required")
        @Positive(message = "Rental days must be greater than zero")
        Integer days) {
}
