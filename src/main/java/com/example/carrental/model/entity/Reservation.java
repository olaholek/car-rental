package com.example.carrental.model.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate startDate;

    private LocalDate endDate;

    private int amountOfDays;

    private BigDecimal price;

    private Long userId;

    @ManyToOne
    @JoinColumn(name = "car_id", nullable = false)
    private Car car;
}
