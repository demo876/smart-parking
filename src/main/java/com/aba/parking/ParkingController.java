
package com.aba.parking;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/slots")
public class ParkingController {

    private final ParkingSlotRepository repository;

    public ParkingController(ParkingSlotRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<ParkingSlot> getSlots() {
        return repository.findAll();
    }

    @GetMapping("/available/count")
    public long getAvailableSlotCount() {
        return repository.countByOccupiedFalse();
    }

    @GetMapping("/occupied/count")
    public long getOccupiedSlotCount() {
        return repository.countByOccupiedTrue();
    }

    @PostMapping("/book")
    public ParkingSlot bookSlot(@RequestBody BookingRequest request) {

        if (request == null
                || request.ownerName() == null
                || request.vehicleNumber() == null
                || request.ownerName().isBlank()
                || request.vehicleNumber().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Owner name and vehicle number are required"
            );
        }

        String ownerName = request.ownerName().trim();
        String vehicleNumber = request.vehicleNumber().trim().toUpperCase();

        if (ownerName.length() > 100 || vehicleNumber.length() > 20) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Owner name must be at most 100 characters and vehicle number at most 20"
            );
        }

        ParkingSlot slot = repository.findFirstByOccupiedFalseOrderByIdAsc()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "No parking slots are available"
                ));

        slot.setOccupied(true);
        slot.setOwnerName(ownerName);
        slot.setVehicleNumber(vehicleNumber);

        return repository.save(slot);
    }

    @DeleteMapping("/{id}")
    public ParkingSlot releaseSlot(@PathVariable Long id) {

        ParkingSlot slot = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Parking slot not found"
                ));

        if (!slot.isOccupied()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Slot is already available"
            );
        }

        slot.setOccupied(false);
        slot.setOwnerName(null);
        slot.setVehicleNumber(null);

        return repository.save(slot);
    }

    public record BookingRequest(String ownerName, String vehicleNumber) {
    }
}
