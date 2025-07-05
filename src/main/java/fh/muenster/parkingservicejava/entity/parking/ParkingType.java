package fh.muenster.parkingservicejava.entity.parking;

public enum ParkingType {
    ParkingGarage("parking_garage"),
    ParkingSpace("parking_space");

    private final String value;

    ParkingType(final String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}