package fh.muenster.parkingservicejava.entity.parking;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Properties {
    @JsonProperty("LFDNR")
    private int lfdnr;
    private int parkingFree;
    @JsonProperty("NAME")
    private String name;
    @JsonProperty("URL")
    private String url;
    private String parkingTotal;
    private String status;
    private String type;

    public int getLfdnr() {
        return lfdnr;
    }

    public void setLfdnr(final int lfdnr) {
        this.lfdnr = lfdnr;
    }

    public int getParkingFree() {
        return parkingFree;
    }

    public void setParkingFree(final int parkingFree) {
        this.parkingFree = parkingFree;
    }

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(final String url) {
        this.url = url;
    }

    public String getParkingTotal() {
        return parkingTotal;
    }

    public void setParkingTotal(final String parkingTotal) {
        this.parkingTotal = parkingTotal;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(final String status) {
        this.status = status;
    }

    public String getType() {
        return type;
    }

    public void setType(final String type) {
        this.type = type;
    }
}
