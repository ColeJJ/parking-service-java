package fh.muenster.parkingservicejava.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import fh.muenster.parkingservicejava.entity.parking.Parking;
import fh.muenster.parkingservicejava.repository.parking.ParkingRepository;

@RestController
public class ParkingController {

    private final ParkingRepository parkingRepository;

    public ParkingController(final ParkingRepository parkingRepository) {
        this.parkingRepository = parkingRepository;
    }

    @GetMapping("/parkings")
    public List<Parking> getParkings() {
        return parkingRepository.findAll();
    }
}
