package fh.muenster.parkingservicejava.repository.parking;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import fh.muenster.parkingservicejava.entity.parking.Address;

public interface AddressRepository {
    Optional<Address> findByLatitudeAndLongitude(double lat, double lon);

    List<Address> findAll();

    Optional<Address> findById(final UUID id);

    Address save(Address address);
}
