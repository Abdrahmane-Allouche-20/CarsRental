package com.example.carrental.service;

import com.example.carrental.exception.CarUnavailableException;
import com.example.carrental.exception.InvalidReservationException;
import com.example.carrental.inventory.CarInventory;
import com.example.carrental.model.CarType;
import com.example.carrental.model.Reservation;
import com.example.carrental.repository.InMemoryReservationRepository;
import com.example.carrental.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReservationServiceTest {
    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 10, 10, 0);

    private ReservationRepository repository;
    private ReservationService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryReservationRepository();
        CarInventory inventory = new CarInventory();
        AvailabilityService availabilityService = new AvailabilityService(repository, inventory);
        service = new ReservationService(availabilityService, repository);
    }

    @Test
    void reservesEachSupportedCarType() {
        for (CarType type : CarType.values()) {
            Reservation reservation = service.reserve(type, START, 1);
            assertEquals(type, reservation.carType());
        }
    }

    @Test
    void rejectsReservationWhenCapacityIsExhausted() {
        for (int i = 0; i < 3; i++) {
            service.reserve(CarType.SUV, START, 2);
        }

        assertThrows(CarUnavailableException.class,
                () -> service.reserve(CarType.SUV, START.plusDays(1), 1));
    }

    @Test
    void doesNotStoreInvalidReservationRequests() {
        assertThrows(InvalidReservationException.class,
                () -> service.reserve(CarType.SEDAN, START, 0));

        assertEquals(0, repository.findAllByCarType(CarType.SEDAN).size());
    }

    @Test
    void allowsMoreReservationsWhenFleetCapacityPermits() {
        for (int i = 0; i < 4; i++) {
            service.reserve(CarType.SEDAN, START, 1);
        }

        service.reserve(CarType.SEDAN, START, 1);

        assertEquals(5, repository.findAllByCarType(CarType.SEDAN).size());
    }

    @Test
    void allowsConcurrentCallsWithoutOverbooking() throws Exception {
        int requestCount = 12;
        CountDownLatch ready = new CountDownLatch(requestCount);
        CountDownLatch startRequests = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(requestCount);
        List<Future<Boolean>> results = new ArrayList<>();

        try {
            for (int i = 0; i < requestCount; i++) {
                results.add(executor.submit(() -> {
                    ready.countDown();
                    startRequests.await();
                    try {
                        service.reserve(CarType.VAN, START, 1);
                        return true;
                    } catch (CarUnavailableException exception) {
                        return false;
                    }
                }));
            }

            ready.await();
            startRequests.countDown();

            int confirmed = 0;
            for (Future<Boolean> result : results) {
                if (result.get()) {
                    confirmed++;
                }
            }

            assertEquals(2, confirmed);
            assertEquals(2, repository.findAllByCarType(CarType.VAN).size());
        } finally {
            executor.shutdownNow();
        }
    }
}
