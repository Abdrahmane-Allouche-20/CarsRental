package com.example.carrental.controller;

import com.example.carrental.dto.CreateReservationRequest;
import com.example.carrental.dto.ReservationResponse;
import com.example.carrental.model.Reservation;
import com.example.carrental.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse createReservation(
            @Valid @RequestBody CreateReservationRequest request) {
        Reservation reservation = reservationService.reserve(
                request.carType(),
                request.start(),
                request.days());
        return ReservationResponse.confirmed(reservation);
    }
}
