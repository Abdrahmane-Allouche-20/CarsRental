package com.example.carrental.service;

import com.example.carrental.exception.CarUnavailableException;
import com.example.carrental.model.AvailabilityResult;
import com.example.carrental.model.CarType;
import com.example.carrental.model.Reservation;
import com.example.carrental.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ReservationService {
    private final AvailabilityService availabilityService;
    private final ReservationRepository reservationRepository;

    public ReservationService(
            AvailabilityService availabilityService,
            ReservationRepository reservationRepository) {
        this.availabilityService = availabilityService;
        this.reservationRepository = reservationRepository;
    }

    public synchronized Reservation reserve(CarType carType, LocalDateTime start, int rentalDays) {
        AvailabilityResult availability =
                availabilityService.checkAvailability(carType, start, rentalDays);
        if (!availability.available()) {
            throw new CarUnavailableException(
                    "No " + carType + " is available for the requested period");
        }

        Reservation reservation = new Reservation(
                UUID.randomUUID(),
                carType,
                availability.start(),
                availability.end());
        return reservationRepository.save(reservation);
    }
}
