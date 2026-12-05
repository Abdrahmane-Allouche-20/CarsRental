package com.example.carrental.service;

import com.example.carrental.exception.InvalidReservationException;
import com.example.carrental.inventory.CarInventory;
import com.example.carrental.model.AvailabilityResult;
import com.example.carrental.model.CarType;
import com.example.carrental.model.Reservation;
import com.example.carrental.repository.InMemoryReservationRepository;
import com.example.carrental.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AvailabilityServiceTest {
    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 10, 10, 0);

    private ReservationRepository repository;
    private AvailabilityService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryReservationRepository();
        service = new AvailabilityService(repository, new CarInventory());
    }

    @Test
    void reportsDefaultFleetAvailabilityAndCalculatedEnd() {
        AvailabilityResult result = service.checkAvailability(CarType.SUV, START, 3);

        assertTrue(result.available());
        assertEquals(3, result.availableCount());
        assertEquals(START.plusDays(3), result.end());
    }

    @Test
    void allowsConsecutiveReservationsAtTheSameBoundary() {
        repository.save(reservation(START, START.plusDays(3)));

        AvailabilityResult result =
                service.checkAvailability(CarType.SUV, START.plusDays(3), 2);

        assertEquals(3, result.availableCount());
    }

    @Test
    void measuresPeakOccupancyInsteadOfCountingAllIntersectingReservations() {
        repository.save(reservation(START, START.plusDays(2)));
        repository.save(reservation(START.plusDays(2), START.plusDays(4)));

        AvailabilityResult result =
                service.checkAvailability(CarType.SUV, START.plusDays(1), 2);

        assertEquals(2, result.availableCount());
    }

    @Test
    void rejectsZeroAndNegativeRentalDays() {
        assertThrows(InvalidReservationException.class,
                () -> service.checkAvailability(CarType.SUV, START, 0));
        assertThrows(InvalidReservationException.class,
                () -> service.checkAvailability(CarType.SUV, START, -1));
    }

    @Test
    void rejectsNullCarTypeAndStart() {
        assertThrows(InvalidReservationException.class,
                () -> service.checkAvailability(null, START, 1));
        assertThrows(InvalidReservationException.class,
                () -> service.checkAvailability(CarType.SUV, null, 1));
    }

    @Test
    void rejectsDateTimeOverflow() {
        assertThrows(InvalidReservationException.class,
                () -> service.checkAvailability(CarType.SUV, LocalDateTime.MAX, 1));
    }

    @Test
    void reportsUnavailableWhenAllCarsAreOccupied() {
        for (int i = 0; i < 3; i++) {
            repository.save(reservation(START, START.plusDays(3)));
        }

        AvailabilityResult result = service.checkAvailability(CarType.SUV, START, 1);

        assertFalse(result.available());
        assertEquals(0, result.availableCount());
    }

    private Reservation reservation(LocalDateTime start, LocalDateTime end) {
        return new Reservation(UUID.randomUUID(), CarType.SUV, start, end);
    }
}
