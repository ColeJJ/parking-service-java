package fh.muenster.parkingservicejava.entity.parking;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;

@XmlAccessorType(XmlAccessType.FIELD)
public class MsParkingPlaceXml {

    @XmlElement(name = "bezeichnung")
    private String name;
    @XmlElement(name = "gesamt")
    private Integer parkingTotal;
    @XmlElement(name = "frei")
    private Integer parkingFree;
    private String status;

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(final String status) {
        this.status = status;
    }

    public Integer getParkingTotal() {
        return parkingTotal;
    }

    public void setParkingTotal(final Integer parkingTotal) {
        this.parkingTotal = parkingTotal;
    }

    public Integer getParkingFree() {
        return parkingFree;
    }

    public void setParkingFree(final Integer parkingFree) {
        this.parkingFree = parkingFree;
    }
}
