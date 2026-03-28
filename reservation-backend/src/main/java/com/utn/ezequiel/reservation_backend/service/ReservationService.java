package com.utn.ezequiel.reservation_backend.service;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.utn.ezequiel.reservation_backend.exception.BusinessRuleViolationException;
import com.utn.ezequiel.reservation_backend.model.entity.ReservationStatus;
import com.utn.ezequiel.reservation_backend.model.entity.reservation;
import com.utn.ezequiel.reservation_backend.repository.ReservationRepository;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;

    public ReservationService(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public reservation createReservation(reservation reservation) {
        if (reservation == null) {
            throw new BusinessRuleViolationException("Reservation cannot be null");
        }
        if (reservation.getDate() == null || reservation.getTime() == null) {
            throw new BusinessRuleViolationException("Reservation date and time are mandatory");
        }
        if (reservationRepository.existsByDateAndTimeAndStatus(
                reservation.getDate(),
                reservation.getTime(),
                ReservationStatus.ACTIVATE)) {
            throw new BusinessRuleViolationException(
                    "There is already an active reservation at the same date and time",
                    HttpStatus.CONFLICT);
        }
        reservation.setStatus(ReservationStatus.ACTIVATE);
        return reservationRepository.save(reservation);
    }

    @Transactional
    public reservation cancelReservation(Long id) {
        if (id == null) {
            throw new BusinessRuleViolationException("Reservation id cannot be null");
        }
        reservation reservation = reservationRepository
                .findById(id)
                .orElseThrow(() -> new BusinessRuleViolationException(
                        "Reservation not found with id: " + id,
                        HttpStatus.NOT_FOUND));
        if (ReservationStatus.CANCELLED.equals(reservation.getStatus())) {
            throw new BusinessRuleViolationException(
                    "Reservation already cancelled", HttpStatus.CONFLICT);
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(reservation);
    }

    @Transactional(readOnly = true)
    public List<reservation> findAll() {
        return reservationRepository.findAll();
    }

    public Optional<reservation> findById(Long id) {
        return reservationRepository.findById(id);
    }
}
