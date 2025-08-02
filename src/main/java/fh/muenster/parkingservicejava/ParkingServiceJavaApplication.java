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
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import fh.muenster.parkingservicejava.entity.capacity.Capacity;
import fh.muenster.parkingservicejava.entity.parking.Address;
import fh.muenster.parkingservicejava.entity.parking.MsParkingPlaceXml;
import fh.muenster.parkingservicejava.entity.parking.MsParkingResponseJson;
import fh.muenster.parkingservicejava.entity.parking.MsParkingResponseXml;
import fh.muenster.parkingservicejava.entity.parking.Parking;
import fh.muenster.parkingservicejava.entity.parking.ParkingState;
import fh.muenster.parkingservicejava.entity.parking.ParkingType;
import fh.muenster.parkingservicejava.entity.parking.Properties;
import fh.muenster.parkingservicejava.repository.capacity.CapacityRepository;
import fh.muenster.parkingservicejava.repository.parking.ParkingRepository;

@SpringBootApplication
@EnableTransactionManagement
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
        final MsParkingResponseJson parkingResp = restClient.get().uri("https://api.dashboard.smartcity.ms/parking").accept(MediaType.APPLICATION_JSON).retrieve().body(MsParkingResponseJson.class);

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
                final MsParkingResponseXml capacityResp = restClient.get().uri("https://www.stadt-muenster.de/ms/tiefbauamt/pls/PLS-INet.xml").accept(MediaType.APPLICATION_XML).retrieve().body(MsParkingResponseXml.class);

                capacityRepository.resetLatest();

                if (capacityResp != null) {
                    final List<Capacity> capacities = new ArrayList<>();
                    final List<MsParkingPlaceXml> notFoundParkings = new ArrayList<>();
                    final List<Parking> stateCheckedParkings = new ArrayList<>();


                    for (final MsParkingPlaceXml parking : capacityResp.getFeatures()) {
                        final String substring = "%" + parking.getName().substring(parking.getName().length() - 10);
                        final Parking p = parkingRepository.findByNameLikeAndParkingTotal(parking.getName(), parking.getParkingTotal(), substring);

                        if (Objects.nonNull(p)) {
                            final Capacity c = new Capacity();

                            c.setParkingId(p.getId());
                            c.setName(parking.getName());
                            c.setTimestamp(LocalDateTime.now());
                            c.setParkingFree(parking.getParkingFree());
                            c.setLatest(true);

                            capacities.add(c);

                            final ParkingState s = Objects.equals(parking.getStatus(), "frei") ? ParkingState.Open : ParkingState.Closed;
                            if (!Objects.equals(p.getState(), s)) {
                                p.setState(s);
                                parkingRepository.save(p);
                            }

                            stateCheckedParkings.add(p);
                        } else {
                            notFoundParkings.add(parking);
                        }
                    }

                    capacityRepository.saveAll(capacities);
                    capacities.forEach(c -> System.out.println("Updated capacity for parking with name: " + c.getName()));
                    stateCheckedParkings.forEach(p -> System.out.println("State of the parking with name " + p.getName() + " was checked and updated if necessary."));
                    notFoundParkings.forEach(p -> System.out.println("Could not find parking with name " + p.getName() + " to save capacity and/or update state."));
                }
            }, 0, 5, TimeUnit.MINUTES);
        });
    }
}