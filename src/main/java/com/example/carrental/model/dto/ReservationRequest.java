package com.example.carrental.model.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class ReservationRequest {

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;

    private Long userId;

    @NotNull
    private Long carId;

}
