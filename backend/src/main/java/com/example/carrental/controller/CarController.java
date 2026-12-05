package com.example.carrental.controller;

import com.example.carrental.model.CarType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
public class CarController {
    @GetMapping("/types")
    public List<CarType> getCarTypes() {
        return List.of(CarType.values());
    }
}
