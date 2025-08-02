package fh.muenster.parkingservicejava.entity.capacity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "capacities")
public class Capacity {

    @Id
    @GeneratedValue
    private UUID id;
    private UUID parkingId;
    private String name;
    private int parkingFree;
    private LocalDateTime timestamp;
    private boolean latest;

    public UUID getId() {
        return id;
    }

    public void setId(final UUID id) {
        this.id = id;
    }

    public UUID getParkingId() {
        return parkingId;
    }

    public void setParkingId(final UUID parkingId) {
        this.parkingId = parkingId;
    }

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public int getParkingFree() {
        return parkingFree;
    }

    public void setParkingFree(final int parkingFree) {
        this.parkingFree = parkingFree;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(final LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isLatest() {
        return latest;
    }

    public void setLatest(final boolean latest) {
        this.latest = latest;
    }
}
