package fh.muenster.parkingservicejava.entity.parking;

import java.util.UUID;

import org.hibernate.annotations.ColumnTransformer;

import fh.muenster.parkingservicejava.utils.ParkingStateConverter;
import fh.muenster.parkingservicejava.utils.ParkingTypeConverter;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "parkings")
public class Parking {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name = "";

    private String website;

    @Column(name = "parking_total")
    private int parkingTotal;

    @Column(name = "parking_type")
    @ColumnTransformer(write = "?::parking_type")
    @Convert(converter = ParkingTypeConverter.class)
    private ParkingType parkingType;

    @ColumnTransformer(write = "?::parking_state")
    @Convert(converter = ParkingStateConverter.class)
    private ParkingState state;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id")
    private Address address;

    public UUID getId() {
        return id;
    }

    public void setId(final UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(final String website) {
        this.website = website;
    }

    public int getParkingTotal() {
        return parkingTotal;
    }

    public void setParkingTotal(final int parkingTotal) {
        this.parkingTotal = parkingTotal;
    }

    public ParkingType getParkingType() {
        return parkingType;
    }

    public void setParkingType(final ParkingType parkingType) {
        this.parkingType = parkingType;
    }

    public ParkingState getState() {
        return state;
    }

    public void setState(final ParkingState state) {
        this.state = state;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(final Address address) {
        this.address = address;
    }
}
