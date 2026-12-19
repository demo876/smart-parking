package com.aba.parking;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final ParkingSlotRepository repository;

    public DataInitializer(ParkingSlotRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            for (int number = 1; number <= 12; number++) {
                repository.save(new ParkingSlot(String.format("P-%02d", number)));
            }
        }
    }
}
