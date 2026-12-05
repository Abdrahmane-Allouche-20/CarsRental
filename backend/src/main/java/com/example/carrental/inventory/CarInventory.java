package com.example.carrental.inventory;

import com.example.carrental.model.CarType;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

@Component
public final class CarInventory {
    private final Map<CarType, Integer> capacities = Map.of(
            CarType.SEDAN, 5,
            CarType.SUV, 3,
            CarType.VAN, 2);

    public int capacityFor(CarType type) {
        Objects.requireNonNull(type, "car type must not be null");
        return capacities.get(type);
    }
}
