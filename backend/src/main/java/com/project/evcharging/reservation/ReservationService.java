package com.project.evcharging.reservation;

import com.project.evcharging.charger.Charger;
import com.project.evcharging.charger.ChargerRepository;
import com.project.evcharging.exception.ReservationConflictException;
import com.project.evcharging.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ChargerRepository chargerRepository;
    private final Clock clock;

    public ReservationService(ReservationRepository reservationRepository, ChargerRepository chargerRepository) {
        this.reservationRepository = reservationRepository;
        this.chargerRepository = chargerRepository;
        this.clock = Clock.systemUTC();
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAllByOrderByStartTimeAsc()
                .stream()
                .map(ReservationResponse::fromEntity)
                .toList();
    }

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        Instant now = Instant.now(clock);
        if (!request.startTime().isAfter(now)) {
            throw new IllegalArgumentException("Rezerwacja nie może zaczynać się w przeszłości.");
        }

        Charger charger = chargerRepository.findById(request.chargerId())
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono ładowarki o ID: " + request.chargerId()));

        Instant endTime = request.startTime().plus(request.durationHours(), ChronoUnit.HOURS);

        boolean hasConflict = reservationRepository.existsOverlappingReservation(
                charger.getId(),
                request.startTime(),
                endTime
        );

        if (hasConflict) {
            throw new ReservationConflictException("Wybrana ładowarka jest już zarezerwowana w tym przedziale czasowym.");
        }

        Reservation reservation = new Reservation(charger, request.startTime(), endTime);
        Reservation saved = reservationRepository.save(reservation);
        return ReservationResponse.fromEntity(saved);
    }

    @Transactional
    public void cancelReservation(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Nie znaleziono rezerwacji o ID: " + id);
        }
        reservationRepository.deleteById(id);
    }
}
