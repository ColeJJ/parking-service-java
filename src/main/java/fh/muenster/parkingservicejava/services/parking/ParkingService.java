package fh.muenster.parkingservicejava.services.parking;

import fh.muenster.parkingservicejava.repository.parking.ParkingRepository;

public class ParkingService {

    private final ParkingRepository parkingRepository;

    public ParkingService(final ParkingRepository parkingRepository) {
        this.parkingRepository = parkingRepository;
    }
}
