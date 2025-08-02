package fh.muenster.parkingservicejava.entity.parking;

import java.util.List;

public class MsParkingResponseJson {
    private String type;
    private List<MsParkingPlaceJson> features;

    public String getType() {
        return type;
    }

    public void setType(final String type) {
        this.type = type;
    }

    public List<MsParkingPlaceJson> getFeatures() {
        return features;
    }

    public void setFeatures(final List<MsParkingPlaceJson> features) {
        this.features = features;
    }
}
