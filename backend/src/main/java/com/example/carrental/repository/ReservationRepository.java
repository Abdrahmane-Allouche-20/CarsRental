package com.example.carrental.repository;

import com.example.carrental.model.CarType;
import com.example.carrental.model.Reservation;

import java.util.List;

public interface ReservationRepository {
    Reservation save(Reservation reservation);

    List<Reservation> findAllByCarType(CarType carType);
}
