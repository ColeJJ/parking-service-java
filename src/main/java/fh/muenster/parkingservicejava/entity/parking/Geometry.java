package fh.muenster.parkingservicejava.entity.parking;

import java.util.List;

public class Geometry {
    private String type;
    private List<Double> coordinates;

    public String getType() {
        return type;
    }

    public void setType(final String type) {
        this.type = type;
    }

    public List<Double> getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(final List<Double> coordinates) {
        this.coordinates = coordinates;
    }
}
