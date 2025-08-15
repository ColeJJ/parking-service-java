package fh.muenster.parkingservicejava.repository.parking;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import fh.muenster.parkingservicejava.entity.parking.Parking;
import fh.muenster.parkingservicejava.entity.parking.ParkingModificationRequest;
import fh.muenster.parkingservicejava.entity.parking.ParkingModifyResponse;
import fh.muenster.parkingservicejava.entity.parking.ParkingState;

public interface ParkingRepository {
    Optional<Parking> findByNameLikeAndParkingTotal(String name, Integer parkingTotal, String lastCharactersOfName);

    Optional<Parking> findById(UUID id);

    List<Parking> findAll();

    boolean existsByName(String name);

    boolean existsByAddressId(UUID addressId);

    Parking save(Parking p);

    ParkingModifyResponse update(UUID id, ParkingModificationRequest req);

    void updateState(ParkingState state, UUID id);

    void deleteById(UUID id);
}
