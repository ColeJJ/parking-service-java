package fh.muenster.parkingservicejava.entity.parking;

import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "parkhaeuser")
@XmlAccessorType(XmlAccessType.FIELD)
public class MsParkingResponseXml {

    @XmlElement(name = "parkhaus")
    private List<MsParkingPlaceXml> features;

    public List<MsParkingPlaceXml> getFeatures() {
        return features;
    }

    public void setFeatures(final List<MsParkingPlaceXml> features) {
        this.features = features;
    }
}
