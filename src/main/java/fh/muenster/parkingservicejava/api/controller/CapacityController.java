package fh.muenster.parkingservicejava.api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import fh.muenster.parkingservicejava.entity.capacity.Capacity;
import fh.muenster.parkingservicejava.repository.capacity.CapacityRepository;

@RestController
public class CapacityController {

    private final CapacityRepository capacityRepository;

    public CapacityController(final CapacityRepository capacityRepository) {
        this.capacityRepository = capacityRepository;
    }

    @GetMapping("/api/v1/capacities")
    public List<Capacity> getCapacities() {
        return capacityRepository.findAll();
    }
}
