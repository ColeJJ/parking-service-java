package fh.muenster.parkingservicejava.entity.parking;

import java.util.List;

public class Geometry {
    private String type;
    private List<Float> coordinates;

    public String getType() {
        return type;
    }

    public void setType(final String type) {
        this.type = type;
    }

    public List<Float> getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(final List<Float> coordinates) {
        this.coordinates = coordinates;
    }
}
