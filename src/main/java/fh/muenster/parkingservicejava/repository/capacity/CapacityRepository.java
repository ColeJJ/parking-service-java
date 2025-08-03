package fh.muenster.parkingservicejava.repository.capacity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import fh.muenster.parkingservicejava.entity.capacity.Capacity;

public interface CapacityRepository {
    List<Capacity> findAllOrderByTimestampDesc();

    Optional<Capacity> findLatestByParkingId(final UUID parkingId);

    List<Capacity> findByLatestTrue();

    void resetLatest();

    void save(final Capacity capacity);
}