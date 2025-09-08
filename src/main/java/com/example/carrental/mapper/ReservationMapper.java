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
        Reservation reservation = new Reservation();
        reservation.setAmountOfDays(amountOfDays);
        reservation.setStartDate(reservationRequest.getStartDate());
        reservation.setEndDate(reservationRequest.getEndDate());
        reservation.setPrice(price);
        reservation.setCar(carToReserve);
        reservation.setUserId(reservationRequest.getUserId());
        return reservation;
    }

    public static ReservationResponse mapToResponse(Reservation entity) {
        if (entity == null) {
            return null;
        }
        ReservationResponse response = new ReservationResponse();
        response.setId(entity.getId());
        response.setStartDate(entity.getStartDate());
        response.setEndDate(entity.getEndDate());
        response.setPrice(entity.getPrice());
        response.setAmountOfDays(entity.getAmountOfDays());
        response.setUserId(entity.getUserId());
        response.setCar(mapCarToDTO(entity.getCar()));
        return response;
    }

    private static CarDTO mapCarToDTO(Car car) {
        if (car == null) {
            return null;
        }
        CarDTO carDto = new CarDTO();
        carDto.setId(car.getId());
        carDto.setBrand(car.getBrand());
        carDto.setPricePerDay(car.getPricePerDay());
        carDto.setModel(car.getModel());
        carDto.setYear(car.getProductionYear());
        carDto.setType(car.getType() != null ? car.getType().name() : null);
        return carDto;
    }
}
