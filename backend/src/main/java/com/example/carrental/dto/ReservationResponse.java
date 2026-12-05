package com.example.carrental.dto;

import com.example.carrental.model.CarType;
import com.example.carrental.model.Reservation;

import java.time.LocalDateTime;
import java.util.UUID;

public record ReservationResponse(
        UUID reservationId,
        CarType carType,
        LocalDateTime start,
        LocalDateTime end,
        String status) {

    public static ReservationResponse confirmed(Reservation reservation) {
        return new ReservationResponse(
                reservation.id(),
                reservation.carType(),
                reservation.start(),
                reservation.end(),
                "CONFIRMED");
    }
}
