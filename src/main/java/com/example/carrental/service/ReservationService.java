package com.example.carrental.service;

import com.example.carrental.exception.CarNotAvailableException;
import com.example.carrental.exception.CarNotFoundException;
import com.example.carrental.exception.InvalidDatesException;
import com.example.carrental.mapper.ReservationMapper;
import com.example.carrental.model.dto.ReservationRequest;
import com.example.carrental.model.dto.ReservationResponse;
import com.example.carrental.model.entity.Car;
import com.example.carrental.model.entity.Reservation;
import com.example.carrental.repository.CarRepository;
import com.example.carrental.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CarRepository carRepository;

    public ReservationService(ReservationRepository reservationRepository, CarRepository carRepository) {
        this.reservationRepository = reservationRepository;
        this.carRepository = carRepository;
    }

    public ReservationResponse createReservation(ReservationRequest request) {

        Optional<Car> optionalCar = carRepository.findById(request.getCarId());
        if (optionalCar.isEmpty()) {
            throw new CarNotFoundException("Car not found");
        }

        if (request.getStartDate().isBefore(LocalDate.now()) || request.getEndDate().isBefore(LocalDate.now())) {
            throw new InvalidDatesException("Start date and end date cannot be past dates");
        }

        if (!request.getEndDate().isAfter(request.getStartDate())) {
            throw new InvalidDatesException("Start date must be before end date");
        }

        if (!isCarAvailable(request.getCarId(), request.getStartDate(), request.getEndDate())) {
            throw new CarNotAvailableException("Car is already reserved during this period");
        }

        Car carToReserve = optionalCar.get();
        int amountOfDays = (int) ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate());
        BigDecimal price = carToReserve.getPricePerDay().multiply(BigDecimal.valueOf(amountOfDays));

        Reservation reservationToSave = ReservationMapper.mapToEntity(request, amountOfDays, price, carToReserve);
        Reservation savedReservation = reservationRepository.save(reservationToSave);

        return ReservationMapper.mapToResponse(savedReservation);
    }

    private boolean isCarAvailable(Long carId, LocalDate startDate, LocalDate endDate) {
        Long count = reservationRepository.countOverlappingReservations(carId, startDate, endDate);
        return count == 0;
    }

}
