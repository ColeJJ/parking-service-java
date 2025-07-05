package fh.muenster.parkingservicejava.entity.parking;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ParkingCreationRequest(String name, String website, @JsonProperty("parking_total") int parkingTotal, @JsonProperty("parking_type") ParkingType parkingType, ParkingState state, double latitude, double longitude) {
}
