package fh.muenster.parkingservicejava;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import java.util.Objects;
import java.util.Optional;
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
import fh.muenster.parkingservicejava.entity.parking.MsParkingPlaceJson;
import fh.muenster.parkingservicejava.entity.parking.MsParkingPlaceXml;
import fh.muenster.parkingservicejava.entity.parking.MsParkingResponseJson;
import fh.muenster.parkingservicejava.entity.parking.MsParkingResponseXml;
import fh.muenster.parkingservicejava.entity.parking.Parking;
import fh.muenster.parkingservicejava.entity.parking.ParkingState;
import fh.muenster.parkingservicejava.entity.parking.ParkingType;
import fh.muenster.parkingservicejava.entity.parking.Properties;
import fh.muenster.parkingservicejava.repository.capacity.CapacityRepository;
import fh.muenster.parkingservicejava.repository.parking.AddressRepository;
import fh.muenster.parkingservicejava.repository.parking.ParkingRepository;

@SpringBootApplication
@EnableTransactionManagement
public class ParkingServiceJavaApplication implements CommandLineRunner {

    private final ParkingRepository parkingRepository;
    private final CapacityRepository capacityRepository;
    private final AddressRepository addressRepository;

    public ParkingServiceJavaApplication(final ParkingRepository parkingRepository, final CapacityRepository capacityRepository, final AddressRepository addressRepository) {
        this.parkingRepository = parkingRepository;
        this.capacityRepository = capacityRepository;
        this.addressRepository = addressRepository;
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
            final List<Parking> newParkings = new ArrayList<>();

            for (final MsParkingPlaceJson msp : parkingResp.getFeatures()) {
                final Properties obj = msp.getProperties();

                if (!parkingRepository.existsByName(msp.getProperties().getName())) {
                    final Parking p = new Parking();
                    p.setName(obj.getName());
                    p.setWebsite(obj.getUrl());
                    p.setParkingTotal(Integer.parseInt(obj.getParkingTotal()));
                    p.setParkingType(Objects.equals(obj.getType(), "Parkhaus") ? ParkingType.ParkingGarage : ParkingType.ParkingSpace);
                    p.setState(Objects.equals(obj.getStatus(), "frei") ? ParkingState.Open : ParkingState.Closed);

                    final double lat = msp.getGeometry().getCoordinates().getFirst();
                    final double lon = msp.getGeometry().getCoordinates().getLast();
                    final Address a;

                    final Optional<Address> addrOpt = addressRepository.findByLatitudeAndLongitude(lat, lon);

                    if (addrOpt.isEmpty()) {
                        a = new Address();
                        a.setLatitude(msp.getGeometry().getCoordinates().getFirst());
                        a.setLongitude(msp.getGeometry().getCoordinates().getLast());

                        addressRepository.save(a);
                    } else {
                        a = addrOpt.get();
                    }

                    p.setAddress(a);

                    parkingRepository.save(p);
                    newParkings.add(p);
                }
            }

            newParkings.forEach(p -> System.out.println("Inserted new parking with name: " + p.getName()));
        }

        Thread.ofVirtual().start(() -> {
            final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
            scheduler.scheduleAtFixedRate(() -> {
                try {
                    final MsParkingResponseXml capacityResp = restClient.get().uri("https://www.stadt-muenster.de/ms/tiefbauamt/pls/PLS-INet.xml").accept(MediaType.APPLICATION_XML).retrieve().body(MsParkingResponseXml.class);

                    capacityRepository.resetLatest();

                    if (capacityResp != null) {
                        final List<Capacity> capacities = new ArrayList<>();
                        final List<MsParkingPlaceXml> notFoundParkings = new ArrayList<>();
                        final List<Parking> stateCheckedParkings = new ArrayList<>();

                        for (final MsParkingPlaceXml parking : capacityResp.getFeatures()) {
                            final String substring = "%" + parking.getName().substring(parking.getName().length() - 10);
                            final Optional<Parking> pOpt = parkingRepository.findByNameLikeAndParkingTotal(parking.getName(), parking.getParkingTotal(), substring);

                            if (pOpt.isPresent()) {
                                final Parking p = pOpt.get();
                                final Capacity c = new Capacity();

                                c.setParkingId(p.getId());
                                c.setName(parking.getName());
                                c.setTimestamp(LocalDateTime.now());
                                c.setParkingFree(parking.getParkingFree());
                                c.setLatest(true);

                                capacityRepository.save(c);
                                capacities.add(c);

                                final ParkingState s = Objects.equals(parking.getStatus(), "frei") ? ParkingState.Open : ParkingState.Closed;
                                if (!Objects.equals(p.getState(), s)) {
                                    p.setState(s);
                                    parkingRepository.updateState(p.getState(), p.getId());
                                }

                                stateCheckedParkings.add(p);
                            } else {
                                notFoundParkings.add(parking);
                            }
                        }

                        capacities.forEach(c -> System.out.println("Updated capacity for parking with name: " + c.getName()));
                        stateCheckedParkings.forEach(p -> System.out.println("State of the parking with name " + p.getName() + " was checked and updated if necessary."));
                        notFoundParkings.forEach(p -> System.out.println("Could not find parking with name " + p.getName() + " to save capacity and/or update state."));
                    }
                } catch (final Exception e) {
                    throw new RuntimeException(e);
                }
            }, 0, 1, TimeUnit.MINUTES);
        });
    }
}