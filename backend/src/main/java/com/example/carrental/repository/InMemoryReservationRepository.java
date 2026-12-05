package com.example.carrental.repository;

import com.example.carrental.model.CarType;
import com.example.carrental.model.Reservation;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class InMemoryReservationRepository implements ReservationRepository {
    private final ConcurrentMap<java.util.UUID, Reservation> reservations = new ConcurrentHashMap<>();

    @Override
    public Reservation save(Reservation reservation) {
        Reservation existing = reservations.putIfAbsent(reservation.id(), reservation);
        if (existing != null) {
            throw new IllegalStateException("Reservation ID already exists: " + reservation.id());
        }
        return reservation;
    }

    @Override
    public List<Reservation> findAllByCarType(CarType carType) {
        return reservations.values().stream()
                .filter(reservation -> reservation.carType() == carType)
                .toList();
    }
}
