package fh.muenster.parkingservicejava.entity.parking;

public enum ParkingState {
    Open("open"),
    Closed("closed");

    private final String value;

    ParkingState(final String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
