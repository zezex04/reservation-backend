package com.utn.ezequiel.reservation_backend.repository;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.jpa.repository.JpaRepository;

import com.utn.ezequiel.reservation_backend.model.entity.ReservationStatus;
import com.utn.ezequiel.reservation_backend.model.entity.reservation;

public interface ReservationRepository extends JpaRepository<reservation, Long> {

    boolean existsByDateAndTimeAndStatus(LocalDate date, LocalTime time, ReservationStatus status);

}
