package fh.muenster.parkingservicejava;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import fh.muenster.parkingservicejava.entity.capacity.Capacity;
import fh.muenster.parkingservicejava.entity.parking.Address;
import fh.muenster.parkingservicejava.entity.parking.MsParkingPlace;
import fh.muenster.parkingservicejava.entity.parking.MsParkingResponse;
import fh.muenster.parkingservicejava.entity.parking.Parking;
import fh.muenster.parkingservicejava.entity.parking.ParkingState;
import fh.muenster.parkingservicejava.entity.parking.ParkingType;
import fh.muenster.parkingservicejava.entity.parking.Properties;
import fh.muenster.parkingservicejava.repository.capacity.CapacityRepository;
import fh.muenster.parkingservicejava.repository.parking.ParkingRepository;

@SpringBootApplication
public class ParkingServiceJavaApplication implements CommandLineRunner {

    private final ParkingRepository parkingRepository;
    private final CapacityRepository capacityRepository;

    public ParkingServiceJavaApplication(final ParkingRepository parkingRepository, final CapacityRepository capacityRepository) {
        this.parkingRepository = parkingRepository;
        this.capacityRepository = capacityRepository;
    }

    public static void main(final String[] args) {
        SpringApplication.run(ParkingServiceJavaApplication.class, args);
    }


    @Override
    @Transactional
    public void run(final String... args) {
        final RestClient restClient = RestClient.create();
        final MsParkingResponse parkingResp = restClient.get().uri("https://api.dashboard.smartcity.ms/parking").accept(MediaType.APPLICATION_JSON).retrieve().body(MsParkingResponse.class);

        if (parkingResp != null) {
            final List<Parking> parkings = parkingResp.getFeatures().stream().map(f -> {
                final Properties obj = f.getProperties();
                final Parking p = new Parking();
                p.setName(obj.getName());
                p.setWebsite(obj.getUrl());
                p.setParkingTotal(Integer.parseInt(obj.getParkingTotal()));
                p.setParkingType(Objects.equals(obj.getType(), "Parkhaus") ? ParkingType.ParkingGarage : ParkingType.ParkingSpace);
                p.setState(Objects.equals(obj.getStatus(), "frei") ? ParkingState.Open : ParkingState.Closed);

                final Address a = new Address();
                a.setLatitude(f.getGeometry().getCoordinates().getFirst());
                a.setLongitude(f.getGeometry().getCoordinates().getLast());
                p.setAddress(a);

                return p;
            }).toList();

            final List<Parking> newParkings = parkings.stream().filter(p -> !parkingRepository.existsByName(p.getName())).toList();

            parkingRepository.saveAll(newParkings);

            newParkings.forEach(p -> System.out.println("Inserted new parking with name: " + p.getName()));
        }

        Thread.ofVirtual().start(() -> {
            final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
            scheduler.scheduleAtFixedRate(() -> {
                final MsParkingResponse capacityResp = restClient.get().uri("https://api.dashboard.smartcity.ms/parking").accept(MediaType.APPLICATION_JSON).retrieve().body(MsParkingResponse.class);
                if (capacityResp != null) {
                    final List<Capacity> capacities = new ArrayList<>();
                    for (final MsParkingPlace msp : capacityResp.getFeatures()) {
                        final Properties obj = msp.getProperties();

                        final Capacity c = new Capacity();
                        final Parking p = parkingRepository.findByName(obj.getName());
                        c.setParkingId(p.getId());
                        c.setName(obj.getName());
                        c.setTimestamp(LocalDateTime.now());
                        c.setParkingFree(obj.getParkingFree());

                        capacities.add(c);

                        final Parking existP = parkingRepository.findByName(msp.getProperties().getName());

                        if (Objects.nonNull(existP)) {
                            final ParkingState s = Objects.equals(msp.getProperties().getStatus(), "frei") ? ParkingState.Open : ParkingState.Closed;
                            if (!Objects.equals(existP.getState(), s)) {
                                existP.setState(s);
                                parkingRepository.save(existP);
                            }

                            System.out.println("State of the parking with name " + existP.getName() + " was checked and updated if necessary.");
                        }
                    }

                    capacityRepository.saveAll(capacities);
                    capacities.forEach(c -> System.out.println("Updated capacity for parking with name: " + c.getName()));
                }
            }, 0, 5, TimeUnit.MINUTES);
        });
    }
}