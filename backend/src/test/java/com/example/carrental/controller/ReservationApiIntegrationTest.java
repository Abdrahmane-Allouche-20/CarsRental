package com.example.carrental.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ReservationApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsSupportedCarTypes() throws Exception {
        mockMvc.perform(get("/api/cars/types")
                        .header("Origin", "http://127.0.0.1:5173"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Access-Control-Allow-Origin",
                        "http://127.0.0.1:5173"))
                .andExpect(jsonPath("$", containsInAnyOrder("SEDAN", "SUV", "VAN")));
    }

    @Test
    void checksAvailabilityAndCalculatesEndTime() throws Exception {
        mockMvc.perform(get("/api/availability")
                        .queryParam("carType", "SUV")
                        .queryParam("start", "2030-01-10T10:00:00")
                        .queryParam("days", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available", is(true)))
                .andExpect(jsonPath("$.availableCount", is(3)))
                .andExpect(jsonPath("$.end", is("2030-01-13T10:00:00")));
    }

    @Test
    void createsReservationAndReturnsConfirmation() throws Exception {
        mockMvc.perform(post("/api/reservations")
                        .contentType("application/json")
                        .content("""
                                {
                                  "carType": "VAN",
                                  "start": "2030-02-10T10:00:00",
                                  "days": 2
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reservationId").exists())
                .andExpect(jsonPath("$.carType", is("VAN")))
                .andExpect(jsonPath("$.end", is("2030-02-12T10:00:00")))
                .andExpect(jsonPath("$.status", is("CONFIRMED")));
    }

    @Test
    void rejectsInvalidRequestWithStructuredBadRequest() throws Exception {
        mockMvc.perform(post("/api/reservations")
                        .contentType("application/json")
                        .content("""
                                {
                                  "carType": "SUV",
                                  "start": "2030-03-10T10:00:00",
                                  "days": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.details.days").exists());
    }

    @Test
    void rejectsInvalidAvailabilityParametersAsBadRequest() throws Exception {
        mockMvc.perform(get("/api/availability")
                        .queryParam("carType", "NOT_A_CAR")
                        .queryParam("start", "2030-03-10T10:00:00")
                        .queryParam("days", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    void rejectsNonPositiveAvailabilityDurationAsBadRequest() throws Exception {
        mockMvc.perform(get("/api/availability")
                        .queryParam("carType", "SUV")
                        .queryParam("start", "2030-03-10T10:00:00")
                        .queryParam("days", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    void returnsConflictWhenFleetCapacityIsExhausted() throws Exception {
        String request = """
                {
                  "carType": "SUV",
                  "start": "2030-04-10T10:00:00",
                  "days": 1
                }
                """;

        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/reservations")
                            .contentType("application/json")
                            .content(request))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(post("/api/reservations")
                        .contentType("application/json")
                        .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }
}
