package com.example.carrental.controller;

import com.example.carrental.dto.AvailabilityResponse;
import com.example.carrental.model.CarType;
import com.example.carrental.service.AvailabilityService;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

import static org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME;

@Validated
@RestController
@RequestMapping("/api/availability")
public class AvailabilityController {
    private final AvailabilityService availabilityService;

    public AvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @GetMapping
    public AvailabilityResponse checkAvailability(
            @RequestParam("carType") @NotNull CarType carType,
            @RequestParam("start") @NotNull @DateTimeFormat(iso = DATE_TIME) LocalDateTime start,
            @RequestParam("days") @NotNull @Positive Integer days) {
        return AvailabilityResponse.from(
                availabilityService.checkAvailability(carType, start, days));
    }
}
