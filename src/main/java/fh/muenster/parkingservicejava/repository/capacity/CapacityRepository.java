package fh.muenster.parkingservicejava.repository.capacity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import fh.muenster.parkingservicejava.entity.capacity.Capacity;

public interface CapacityRepository extends JpaRepository<Capacity, Long> {
    List<Capacity> findAllByOrderByTimestampDesc();

    @Query("select c from Capacity c where c.parkingId = :id order by c.timestamp desc limit 1")
    Optional<Capacity> findLatestByParkingId(@Param("id") UUID parkingId);

    List<Capacity> findByLatestTrue();

    @Modifying
    @Transactional
    @Query("update Capacity c set c.latest = false where c.latest = true")
    void resetLatest();
}