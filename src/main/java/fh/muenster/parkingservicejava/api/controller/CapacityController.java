package fh.muenster.parkingservicejava.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import fh.muenster.parkingservicejava.api.utils.DataSuccessResponse;
import fh.muenster.parkingservicejava.entity.capacity.Capacity;
import fh.muenster.parkingservicejava.repository.capacity.CapacityRepository;
import fh.muenster.parkingservicejava.repository.capacity.CapacityRepositoryImpl;

@RestController
public class CapacityController {

    private final CapacityRepository capacityRepository;

    public CapacityController(final CapacityRepository capacityRepository) {
        this.capacityRepository = capacityRepository;
    }

    @GetMapping("/api/v1/capacities")
    public DataSuccessResponse<List<Capacity>> getCapacities() {
        return new DataSuccessResponse<>(HttpStatus.OK.value(), capacityRepository.findAllOrderByTimestampDesc());
    }

    @GetMapping("/api/v1/live_capacities")
    public DataSuccessResponse<List<Capacity>> getLiveCapacities() {
        return new DataSuccessResponse<>(HttpStatus.OK.value(), capacityRepository.findByLatestTrue());
    }
}
