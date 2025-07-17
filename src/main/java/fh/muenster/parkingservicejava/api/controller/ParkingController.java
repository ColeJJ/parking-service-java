package fh.muenster.parkingservicejava.api.controller;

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

import fh.muenster.parkingservicejava.api.utils.DataMessageResponse;
import fh.muenster.parkingservicejava.api.utils.DataSuccessResponse;
import fh.muenster.parkingservicejava.entity.capacity.Capacity;
import fh.muenster.parkingservicejava.entity.parking.Address;
import fh.muenster.parkingservicejava.entity.parking.Parking;
import fh.muenster.parkingservicejava.entity.parking.ParkingCreationRequest;
import fh.muenster.parkingservicejava.entity.parking.ParkingModificationRequest;
import fh.muenster.parkingservicejava.repository.capacity.CapacityRepository;
import fh.muenster.parkingservicejava.repository.parking.AddressRepository;
import fh.muenster.parkingservicejava.repository.parking.ParkingRepository;

// todo: response keys passen noch nicht -> bsp parkingId anstelle von parking_id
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
    public DataSuccessResponse<List<Parking>> getParkings() {
        return new DataSuccessResponse<>(HttpStatus.OK.value(), parkingRepository.findAll());
    }

    @PostMapping("/api/v1/parking")
    public DataSuccessResponse<Parking> createParking(@RequestBody final ParkingCreationRequest body) {
        final Address a;
        final Optional<Address> aOpt = addressRepository.findByLatitudeAndLongitude(body.latitude(), body.longitude());

        if (aOpt.isPresent()) {
            if (parkingRepository.existsByAddressId(aOpt.get().getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Address is already used.");
            }

            a = aOpt.get();
        } else {
            a = new Address();
            a.setLatitude(body.latitude());
            a.setLongitude(body.longitude());
        }

        final Parking p = new Parking();
        p.setName(body.name());
        p.setWebsite(body.website());
        p.setParkingTotal(body.parkingTotal());
        p.setParkingType(body.parkingType());
        p.setState(body.state());
        p.setAddress(a);

        return new DataSuccessResponse<>(HttpStatus.CREATED.value(), parkingRepository.save(p));
    }

    @GetMapping("/api/v1/parking/{id}")
    public DataSuccessResponse<Parking> getParking(@PathVariable final UUID id) {
        return new DataSuccessResponse<>(HttpStatus.OK.value(), parkingRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parking with id '" + id + "' not found.")));
    }

    @GetMapping("/api/v1/addresses")
    public DataSuccessResponse<List<Address>> getAddresses() {
        return new DataSuccessResponse<>(HttpStatus.OK.value(), addressRepository.findAll());
    }

    @GetMapping("/api/v1/address/{id}")
    public DataSuccessResponse<Address> getAddressById(@PathVariable final UUID id) {
        return new DataSuccessResponse<>(HttpStatus.OK.value(), addressRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Address with id '" + id + "' not found")));
    }

    @GetMapping("/api/v1/parking/{id}/capacity")
    public DataSuccessResponse<Capacity> getParkingCapacity(@PathVariable final UUID id) {
        return new DataSuccessResponse<>(HttpStatus.OK.value(), capacityRepository.findLatestByParkingId(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Capacity for parking with id '" + id + "' not found")));
    }

    @PutMapping("/api/v1/parking/{id}")
    public DataSuccessResponse<Parking> modifyParking(@PathVariable final UUID id, @RequestBody final ParkingModificationRequest body) {
        final Parking p = parkingRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parking with id'" + id + "' not found."));

        Optional.ofNullable(body.state()).ifPresent(p::setState);
        Optional.ofNullable(body.parkingType()).ifPresent(p::setParkingType);
        Optional.ofNullable(body.name()).ifPresent(p::setName);
        Optional.ofNullable(body.parkingTotal()).ifPresent(p::setParkingTotal);
        Optional.ofNullable(body.website()).ifPresent(p::setWebsite);

        return new DataSuccessResponse<>(HttpStatus.OK.value(), parkingRepository.save(p));
    }

    @DeleteMapping("/api/v1/parking/{id}")
    public DataMessageResponse deleteParking(@PathVariable final UUID id) {
        parkingRepository.deleteById(id);
        return new DataMessageResponse(HttpStatus.OK.value(), "Successfully removed the parking.");
    }
}
