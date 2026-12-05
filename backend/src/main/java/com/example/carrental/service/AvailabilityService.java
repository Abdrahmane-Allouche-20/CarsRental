package com.example.carrental.service;

import com.example.carrental.exception.InvalidReservationException;
import com.example.carrental.inventory.CarInventory;
import com.example.carrental.model.AvailabilityResult;
import com.example.carrental.model.CarType;
import com.example.carrental.model.Reservation;
import com.example.carrental.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class AvailabilityService {
    private final ReservationRepository reservationRepository;
    private final CarInventory inventory;

    public AvailabilityService(ReservationRepository reservationRepository, CarInventory inventory) {
        this.reservationRepository = reservationRepository;
        this.inventory = inventory;
    }

    public AvailabilityResult checkAvailability(CarType carType, LocalDateTime start, int rentalDays) {
        validateRequest(carType, start, rentalDays);
        LocalDateTime end = calculateEnd(start, rentalDays);
        List<Reservation> reservations = reservationRepository.findAllByCarType(carType);
        int peakOccupancy = peakOccupancy(reservations, start, end);

        return new AvailabilityResult(
                carType,
                start,
                end,
                inventory.capacityFor(carType) - peakOccupancy);
    }

    private static void validateRequest(CarType carType, LocalDateTime start, int rentalDays) {
        if (carType == null) {
            throw new InvalidReservationException("Car type is required");
        }
        if (start == null) {
            throw new InvalidReservationException("Rental start is required");
        }
        if (rentalDays <= 0) {
            throw new InvalidReservationException("Rental days must be greater than zero");
        }
    }

    private static LocalDateTime calculateEnd(LocalDateTime start, int rentalDays) {
        try {
            return start.plusDays(rentalDays);
        } catch (DateTimeException exception) {
            throw new InvalidReservationException(
                    "Rental end is outside the supported date-time range", exception);
        }
    }

    private static int peakOccupancy(
            List<Reservation> reservations,
            LocalDateTime requestedStart,
            LocalDateTime requestedEnd) {
        int occupiedAtStart = 0;
        List<OccupancyEvent> events = new ArrayList<>();

        for (Reservation reservation : reservations) {
            LocalDateTime existingStart = reservation.start();
            LocalDateTime existingEnd = reservation.end();

            if (!existingStart.isAfter(requestedStart) && existingEnd.isAfter(requestedStart)) {
                occupiedAtStart++;
            } else if (existingStart.isAfter(requestedStart)
                    && existingStart.isBefore(requestedEnd)) {
                events.add(new OccupancyEvent(existingStart, 1));
            }

            if (existingEnd.isAfter(requestedStart) && existingEnd.isBefore(requestedEnd)) {
                events.add(new OccupancyEvent(existingEnd, -1));
            }
        }

        events.sort(Comparator.comparing(OccupancyEvent::time));
        int occupied = occupiedAtStart;
        int peak = occupied;
        int index = 0;

        while (index < events.size()) {
            LocalDateTime eventTime = events.get(index).time();
            int change = 0;
            while (index < events.size() && events.get(index).time().equals(eventTime)) {
                change += events.get(index).change();
                index++;
            }
            occupied += change;
            peak = Math.max(peak, occupied);
        }

        return peak;
    }

    private record OccupancyEvent(LocalDateTime time, int change) {
        private OccupancyEvent {
            Objects.requireNonNull(time);
        }
    }
}
