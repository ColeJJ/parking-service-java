package fh.muenster.parkingservicejava.repository.capacity;

import org.springframework.data.jpa.repository.JpaRepository;

import fh.muenster.parkingservicejava.entity.capacity.Capacity;

public interface CapacityRepository extends JpaRepository<Capacity, Long> {
}
