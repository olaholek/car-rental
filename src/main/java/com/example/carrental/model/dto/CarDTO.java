package com.example.carrental.model.dto;

import java.math.BigDecimal;

public class CarDTO {

    private Long id;
    private String brand;
    private BigDecimal pricePerDay;
    private String model;
    private int year;
    private String type;

    public CarDTO(Long id, String brand, BigDecimal pricePerDay, String model, int year, String type) {
        this.id = id;
        this.brand = brand;
        this.pricePerDay = pricePerDay;
        this.model = model;
        this.year = year;
        this.type = type;
    }

    public CarDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public BigDecimal getPricePerDay() {
        return pricePerDay;
    }

    public void setPricePerDay(BigDecimal pricePerDay) {
        this.pricePerDay = pricePerDay;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
