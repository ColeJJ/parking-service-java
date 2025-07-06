package fh.muenster.parkingservicejava.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import fh.muenster.parkingservicejava.entity.capacity.Capacity;
import fh.muenster.parkingservicejava.entity.parking.Address;
import fh.muenster.parkingservicejava.entity.parking.Parking;
import fh.muenster.parkingservicejava.entity.parking.ParkingCreationRequest;
import fh.muenster.parkingservicejava.entity.parking.ParkingModificationRequest;
import fh.muenster.parkingservicejava.repository.capacity.CapacityRepository;
import fh.muenster.parkingservicejava.repository.parking.AddressRepository;
import fh.muenster.parkingservicejava.repository.parking.ParkingRepository;

@RestController
public class ParkingController {

    private final ParkingRepository parkingRepository;
    private final AddressRepository addressRepository;
    private final CapacityRepository capacityRepository;

    public ParkingController(final ParkingRepository parkingRepository, final AddressRepository addressRepository, final CapacityRepository capacityRepository) {
        this.parkingRepository = parkingRepository;
        this.addressRepository = addressRepository;
        this.capacityRepository = capacityRepository;
    }

    @GetMapping("/api/v1/parkings")
    public List<Parking> getParkings() {
        return parkingRepository.findAll();
    }

    @PostMapping("/api/v1/parking")
    public Parking createParking(@RequestBody final ParkingCreationRequest body) {
        addressRepository.findByLatitudeAndLongitude(body.latitude(), body.longitude()).ifPresent(existingAddress -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Address is already used.");
        });

        final Address a = new Address();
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
        return parkingRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parking with id '" + id + "' not found."));
    }

    @GetMapping("/api/v1/addresses")
    public List<Address> getAddresses() {
        return addressRepository.findAll();
    }

    @GetMapping("/api/v1/address/{id}")
    public Address getAddressById(@PathVariable final UUID id) {
        return addressRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Address with id '" + id + "' not found"));
    }

    @GetMapping("/api/v1/parking/{id}/capacity")
    public Capacity getParkingCapacity(@PathVariable final UUID id) {
        return capacityRepository.findLatestByParkingId(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Capacity for parking with id '" + id + "' not found"));
    }

    @PutMapping("/api/v1/parking/{id}")
    public Parking modifyParking(@PathVariable final UUID id, @RequestBody final ParkingModificationRequest body) {
        final Parking p = parkingRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parking with id'" + id + "' not found."));

        Optional.ofNullable(body.state()).ifPresent(p::setState);
        Optional.ofNullable(body.parkingType()).ifPresent(p::setParkingType);
        Optional.ofNullable(body.name()).ifPresent(p::setName);
        Optional.ofNullable(body.parkingTotal()).ifPresent(p::setParkingTotal);
        Optional.ofNullable(body.website()).ifPresent(p::setWebsite);

        return parkingRepository.save(p);
    }

    @DeleteMapping("/api/v1/parking/{id}")
    public String deleteParking(@PathVariable final UUID id) {
        parkingRepository.deleteById(id);
        return "Successfully removed the parking.";
    }
}
