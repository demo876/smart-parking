package com.aba.parking;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {
    Optional<ParkingSlot> findFirstByOccupiedFalseOrderByIdAsc();
}
