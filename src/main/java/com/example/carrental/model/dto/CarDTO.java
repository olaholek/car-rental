package com.example.carrental.model.dto;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public class CarDTO {

    private Long id;
    private String brand;
    private BigDecimal pricePerDay;
    private String model;
    private int year;
    private String type;
}
