package com.example.carrental.mapper;

import com.example.carrental.model.dto.CarDTO;
import com.example.carrental.model.dto.ReservationRequest;
import com.example.carrental.model.dto.ReservationResponse;
import com.example.carrental.model.entity.Car;
import com.example.carrental.model.entity.Reservation;

import java.math.BigDecimal;

public class ReservationMapper {

    public static Reservation mapToEntity(ReservationRequest reservationRequest, int amountOfDays, BigDecimal price, Car carToReserve) {
        if (reservationRequest == null) {
            return null;
        }
        return Reservation.builder()
                .amountOfDays(amountOfDays)
                .startDate(reservationRequest.getStartDate())
                .endDate(reservationRequest.getEndDate())
                .price(price)
                .car(carToReserve)
                .userId(reservationRequest.getUserId())
                .build();
    }

    public static ReservationResponse mapToResponse(Reservation entity) {
        if (entity == null) {
            return null;
        }
        return ReservationResponse.builder()
                .id(entity.getId())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .price(entity.getPrice())
                .amountOfDays(entity.getAmountOfDays())
                .userId(entity.getUserId())
                .car(mapCarToDTO(entity.getCar()))
                .build();
    }

    private static CarDTO mapCarToDTO(Car car) {
        if (car == null) {
            return null;
        }
        return CarDTO.builder()
                .id(car.getId())
                .brand(car.getBrand())
                .pricePerDay(car.getPricePerDay())
                .model(car.getModel())
                .year(car.getYear())
                .type(car.getType().toString())
                .build();
    }
}
