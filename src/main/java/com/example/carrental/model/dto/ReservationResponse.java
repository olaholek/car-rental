package com.example.carrental.model.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
public class ReservationResponse {

    private Long id;
    private LocalDate startDate;
    private LocalDate endDate;
    private int amountOfDays;
    private BigDecimal price;
    private Long userId;
    private CarDTO car;
}
