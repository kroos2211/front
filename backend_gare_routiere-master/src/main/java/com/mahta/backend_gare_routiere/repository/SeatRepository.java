package com.mahta.backend_gare_routiere.repository;

import com.mahta.backend_gare_routiere.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByTripIdAndAvailableTrue(Long tripId);

    Optional<Seat> findByTripIdAndSeatNumber(Long tripId, String seatNumber);

}