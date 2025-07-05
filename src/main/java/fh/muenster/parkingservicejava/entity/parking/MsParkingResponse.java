package fh.muenster.parkingservicejava.entity.parking;

import java.util.List;

public class MsParkingResponse {
    private String type;
    private List<MsParkingPlace> features;

    public String getType() {
        return type;
    }

    public void setType(final String type) {
        this.type = type;
    }

    public List<MsParkingPlace> getFeatures() {
        return features;
    }

    public void setFeatures(final List<MsParkingPlace> features) {
        this.features = features;
    }
}
