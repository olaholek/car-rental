package com.example.carrental.service;

import com.example.carrental.exception.CarNotAvailableException;
import com.example.carrental.exception.CarNotFoundException;
import com.example.carrental.exception.InvalidDatesException;
import com.example.carrental.mapper.ReservationMapper;
import com.example.carrental.model.dto.ReservationRequest;
import com.example.carrental.model.dto.ReservationResponse;
import com.example.carrental.model.entity.Car;
import com.example.carrental.model.entity.CarType;
import com.example.carrental.model.entity.Reservation;
import com.example.carrental.repository.CarRepository;
import com.example.carrental.repository.ReservationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private CarRepository carRepository;

    @InjectMocks
    private ReservationService reservationService;

    private static ReservationRequest createRequest(LocalDate start, LocalDate end, Long carId, Long userId) {
        ReservationRequest request = new ReservationRequest();
        request.setStartDate(start);
        request.setEndDate(end);
        request.setCarId(carId);
        request.setUserId(userId);
        return request;
    }

    private static Car createCar(long id, String brand, String model, int year, BigDecimal pricePerDay, CarType type) {
        Car car = new Car();
        car.setId(id);
        car.setBrand(brand);
        car.setModel(model);
        car.setProductionYear(year);
        car.setPricePerDay(pricePerDay);
        car.setType(type);
        return car;
    }

    @Test
    void shouldThrowExceptionWhenCarNotFound() {
        LocalDate start = LocalDate.now().plusDays(2);
        LocalDate end = start.plusDays(3);
        when(carRepository.findById(100L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.createReservation(createRequest(start, end, 100L, 42L)))
                .isInstanceOf(CarNotFoundException.class)
                .hasMessageContaining("Car not found");

        verify(carRepository).findById(100L);
        verifyNoInteractions(reservationRepository);
    }

    @Test
    void shouldThrowExceptionWhenStartDateIsPast() {
        when(carRepository.findById(1L)).thenReturn(Optional.of(createCar(1, "Toyota", "Corolla", 2022, new BigDecimal("100.00"), CarType.SEDAN)));

        LocalDate startDate = LocalDate.now().minusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(2);

        assertThatThrownBy(() -> reservationService.createReservation(createRequest(startDate, endDate, 1L, 7L)))
                .isInstanceOf(InvalidDatesException.class)
                .hasMessageContaining("Start date and end date cannot be past dates");

        verify(carRepository, times(1)).findById(1L);
        verifyNoInteractions(reservationRepository);
    }

    @Test
    void shouldThrowExceptionWhenEndDateIdBeforeStartDate() {
        when(carRepository.findById(1L)).thenReturn(Optional.of(createCar(1, "Toyota", "Corolla", 2022, new BigDecimal("100.00"), CarType.SEDAN)));

        LocalDate startDate = LocalDate.now().plusDays(3);
        LocalDate endDate = LocalDate.now().plusDays(1);
        assertThatThrownBy(() -> reservationService.createReservation(createRequest(startDate, endDate, 1L, 7L)))
                .isInstanceOf(InvalidDatesException.class)
                .hasMessageContaining("Start date must be before end date");

        verify(carRepository, times(1)).findById(1L);
        verifyNoInteractions(reservationRepository);
    }

    @Test
    void shouldThrowExceptionWhenCarIsNotAvailable() {
        LocalDate start = LocalDate.now().plusDays(2);
        LocalDate end = start.plusDays(3);

        when(carRepository.findById(1L)).thenReturn(Optional.of(createCar(1, "Toyota", "Corolla", 2022, new BigDecimal("100.00"), CarType.SEDAN)));
        when(reservationRepository.countOverlappingReservations(1L, start, end)).thenReturn(1L);

        assertThatThrownBy(() -> reservationService.createReservation(createRequest(start, end, 1L, 7L)))
                .isInstanceOf(CarNotAvailableException.class)
                .hasMessageContaining("Car is already reserved during this period");

        verify(carRepository).findById(1L);
        verify(reservationRepository).countOverlappingReservations(1L, start, end);
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void shouldSaveReservation() {
        LocalDate start = LocalDate.now().plusDays(2);
        LocalDate end = start.plusDays(5);
        int expectedDays = (int) ChronoUnit.DAYS.between(start, end);
        BigDecimal pricePerDay = new BigDecimal("100");
        BigDecimal expectedPrice = pricePerDay.multiply(BigDecimal.valueOf(expectedDays));

        Car car = createCar(3, "Toyota", "Corolla", 2022, pricePerDay, CarType.SEDAN);

        when(carRepository.findById(3L)).thenReturn(Optional.of(car));
        when(reservationRepository.countOverlappingReservations(3L, start, end)).thenReturn(0L);

        try (MockedStatic<ReservationMapper> mocked = mockStatic(ReservationMapper.class)) {
            Reservation mappedEntity = new Reservation();
            mappedEntity.setStartDate(start);
            mappedEntity.setEndDate(end);
            mappedEntity.setAmountOfDays(expectedDays);
            mappedEntity.setPrice(expectedPrice);
            mappedEntity.setUserId(42L);
            mappedEntity.setCar(car);

            mocked.when(() -> ReservationMapper.mapToEntity(any(ReservationRequest.class),
                            anyInt(),
                            any(BigDecimal.class),
                            any(Car.class)))
                    .thenReturn(mappedEntity);

            mappedEntity.setId(10L);
            when(reservationRepository.save(mappedEntity)).thenReturn(mappedEntity);

            ReservationResponse response = new ReservationResponse();
            response.setId(10L);
            response.setStartDate(start);
            response.setEndDate(end);
            response.setAmountOfDays(expectedDays);
            response.setPrice(expectedPrice);
            response.setUserId(42L);
            mocked.when(() -> ReservationMapper.mapToResponse(mappedEntity)).thenReturn(response);

            ReservationRequest request = createRequest(start, end, 3L, 42L);
            ReservationResponse reservationResponse = reservationService.createReservation(request);

            assertThat(reservationResponse.getId()).isEqualTo(10L);
            assertThat(reservationResponse.getStartDate()).isEqualTo(start);
            assertThat(reservationResponse.getEndDate()).isEqualTo(end);
            assertThat(reservationResponse.getAmountOfDays()).isEqualTo(expectedDays);
            assertThat(reservationResponse.getPrice()).isEqualByComparingTo(expectedPrice);

            verify(carRepository).findById(3L);
            verify(reservationRepository).countOverlappingReservations(3L, start, end);
            verify(reservationRepository).save(mappedEntity);

            mocked.verify(() -> ReservationMapper.mapToEntity(
                    any(ReservationRequest.class),
                    anyInt(),
                    any(BigDecimal.class),
                    any(Car.class)
            ));
            mocked.verify(() -> ReservationMapper.mapToResponse(mappedEntity));
        }
    }
}