package fh.muenster.parkingservicejava.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import fh.muenster.parkingservicejava.entity.parking.Address;
import fh.muenster.parkingservicejava.entity.parking.Parking;
import fh.muenster.parkingservicejava.entity.parking.ParkingCreationRequest;
import fh.muenster.parkingservicejava.repository.parking.AddressRepository;
import fh.muenster.parkingservicejava.repository.parking.ParkingRepository;

@RestController
public class ParkingController {

    private final ParkingRepository parkingRepository;
    private final AddressRepository addressRepository;

    public ParkingController(final ParkingRepository parkingRepository, final AddressRepository addressRepository) {
        this.parkingRepository = parkingRepository;
        this.addressRepository = addressRepository;
    }

    @GetMapping("/api/v1/parkings")
    public List<Parking> getParkings() {
        return parkingRepository.findAll();
    }

    @PostMapping("/api/v1/parking")
    public Parking createParking(@RequestBody final ParkingCreationRequest body) {
        final Optional<Address> aOpt = addressRepository.findByLatitudeAndLongitude(body.latitude(), body.longitude());

        if (aOpt.isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Address is already used.");
        }

        final Address a;
        a = new Address();
        a.setLatitude(body.latitude());
        a.setLongitude(body.longitude());

        final Parking p = new Parking();
        p.setName(body.name());
        p.setWebsite(body.website());
        p.setParkingTotal(body.parkingTotal());
        p.setParkingType(body.parkingType());
        p.setState(body.state());
        p.setAddress(a);

        return parkingRepository.save(p);
    }

    @GetMapping("/api/v1/parking/{id}")
    public Parking getParking(@PathVariable final UUID id) {
        final Optional<Parking> pOpt = parkingRepository.findById(id);

        if (pOpt.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Parking with id '" + id + "' not found.");
        }

        return pOpt.get();
    }

    @GetMapping("/api/v1/addresses")
    public List<Address> getAddresses() {
        return addressRepository.findAll();
    }

    @GetMapping("api/v1/address/{id}")
    public Address getAddressById(@PathVariable final UUID id) {
        final Optional<Address> aOpt = addressRepository.findById(id);

        if (aOpt.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Address with id '" + id + "' not found");
        }

        return aOpt.get();
    }

    // todo: .route("/api/v1/parking/{:id}/capacity", get(get_capacity_by_id))
    // todo: .route("/api/v1/parking/{:id}", put(modify_parking))
    // todo: .route("/api/v1/parking/{:id}", delete(delete_parking))
    // todo: .route("/api/v1/capacities", get(get_all_capacities))


}
