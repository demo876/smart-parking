
package com.aba.parking;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ParkingSlotRepository
        extends JpaRepository<ParkingSlot, Long> {

    Optional<ParkingSlot> findFirstByOccupiedFalseOrderByIdAsc();

    long countByOccupiedFalse();

    long countByOccupiedTrue();

    @Query("SELECT COUNT(p) FROM ParkingSlot p WHERE p.occupied = false")
    long getAvailableSlotCount();
}
