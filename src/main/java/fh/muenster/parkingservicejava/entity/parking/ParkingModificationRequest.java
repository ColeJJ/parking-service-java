package fh.muenster.parkingservicejava.entity.parking;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ParkingModificationRequest(String name, String website, @JsonProperty("parking_total") Integer parkingTotal, @JsonProperty("parking_type") ParkingType parkingType, ParkingState state) {
}
