package com.example.carrental.controller;

import com.example.carrental.CarRentalApplication;
import com.example.carrental.exception.CarNotAvailableException;
import com.example.carrental.exception.CarNotFoundException;
import com.example.carrental.exception.InvalidDatesException;
import com.example.carrental.model.dto.CarDTO;
import com.example.carrental.model.dto.ReservationRequest;
import com.example.carrental.model.dto.ReservationResponse;
import com.example.carrental.service.ReservationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK, classes = CarRentalApplication.class)
@AutoConfigureMockMvc
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReservationService reservationService;

    @Autowired
    private ObjectMapper objectMapper;

    private String requestJson(LocalDate start, LocalDate end, Long userId, Long carId) throws Exception {
        ReservationRequest req = new ReservationRequest();
        req.setStartDate(start);
        req.setEndDate(end);
        req.setUserId(userId);
        req.setCarId(carId);
        return objectMapper.writeValueAsString(req);
    }

    @Test
    void shouldCreateReservation() throws Exception {
        ReservationResponse response = new ReservationResponse();
        response.setId(10L);
        response.setStartDate(LocalDate.of(2025, 10, 10));
        response.setEndDate(LocalDate.of(2025, 10, 15));
        response.setAmountOfDays(5);
        response.setPrice(new BigDecimal("500"));
        response.setUserId(42L);
        response.setCar(new CarDTO(3L, "Toyota", new BigDecimal("100"), "Corolla", 2022, "SEDAN"));
        Mockito.when(reservationService.createReservation(any(ReservationRequest.class))).thenReturn(response);

        mockMvc.perform(post("/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson(LocalDate.of(2025, 10, 10),
                                LocalDate.of(2025, 10, 15), 42L, 3L)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(10)))
                .andExpect(jsonPath("$.startDate", is("2025-10-10")))
                .andExpect(jsonPath("$.endDate", is("2025-10-15")))
                .andExpect(jsonPath("$.amountOfDays", is(5)))
                .andExpect(jsonPath("$.price", is(500)))
                .andExpect(jsonPath("$.userId", is(42)))
                .andExpect(jsonPath("$.car.id", is(3)))
                .andExpect(jsonPath("$.car.brand", is("Toyota")))
                .andExpect(jsonPath("$.car.model", is("Corolla")))
                .andExpect(jsonPath("$.car.type", is("SEDAN")));
    }

    @Test
    void shouldNotCreateReservationWhenCarIdIsMissing() throws Exception {
        mockMvc.perform(post("/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson(LocalDate.of(2025, 10, 10),
                                LocalDate.of(2025, 10, 15), 42L, null)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldNotCreateReservationWhenCarNotFound() throws Exception {
        Mockito.when(reservationService.createReservation(any(ReservationRequest.class)))
                .thenThrow(new CarNotFoundException("Car not found"));

        mockMvc.perform(post("/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson(LocalDate.of(2025, 10, 10),
                                LocalDate.of(2025, 10, 15), 42L, 100L)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldNotCreateReservationWhenCarNotAvailable() throws Exception {
        Mockito.when(reservationService.createReservation(any(ReservationRequest.class)))
                .thenThrow(new CarNotAvailableException("Car is already reserved during this period"));

        mockMvc.perform(post("/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson(LocalDate.of(2025, 10, 10),
                                LocalDate.of(2025, 10, 15), 42L, 3L)))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldNotCreateReservationWhenStartDateIsPast() throws Exception {
        Mockito.when(reservationService.createReservation(any(ReservationRequest.class)))
                .thenThrow(new InvalidDatesException("Start date and end date cannot be past dates"));

        mockMvc.perform(post("/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson(LocalDate.of(2025, 9, 5),
                                LocalDate.of(2025, 9, 10), 42L, 3L)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldNotCreateReservationWhenStartDateIsNotBeforeEndDate() throws Exception {
        Mockito.when(reservationService.createReservation(any(ReservationRequest.class)))
                .thenThrow(new InvalidDatesException("Start date must be before end date"));

        mockMvc.perform(post("/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson(LocalDate.of(2025, 10, 5),
                                LocalDate.of(2025, 10, 1), 42L, 3L)))
                .andExpect(status().isBadRequest());
    }
}

