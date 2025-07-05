package fh.muenster.parkingservicejava.repository.parking;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import fh.muenster.parkingservicejava.entity.parking.Address;

public interface AddressRepository extends JpaRepository<Address, UUID> {
    Optional<Address> findByLatitudeAndLongitude(double lat, double lon);
}
