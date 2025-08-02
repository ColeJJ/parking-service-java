package fh.muenster.parkingservicejava.repository.parking;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import fh.muenster.parkingservicejava.entity.parking.Parking;

public interface ParkingRepository extends JpaRepository<Parking, UUID> {
    boolean existsByName(String name);

    @Query("select p from Parking p where p.name = ?1 or (p.parkingTotal = ?2 and p.name like ?3)")
    Parking findByNameLikeAndParkingTotal(String name, Integer parkingTotal, String lastCharactersOfName);

    boolean existsByAddressId(UUID addiressId);
}
