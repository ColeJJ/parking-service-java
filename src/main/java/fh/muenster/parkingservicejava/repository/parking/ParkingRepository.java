package fh.muenster.parkingservicejava.repository.parking;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import fh.muenster.parkingservicejava.entity.parking.Parking;

public interface ParkingRepository extends JpaRepository<Parking, UUID> {
    boolean existsByName(String name);

    Parking findByName(String name);

    boolean existsByAddressId(UUID addiressId);
}
