package fh.muenster.parkingservicejava.entity.parking;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ParkingModificationRequest(
    @NotBlank(message = "Name is required")
    String name,

    @NotBlank(message = "Website is required")
    String website,

    @JsonProperty("parking_total")
    @NotNull(message = "parking_total is required")
    Integer parkingTotal,

    @NotNull(message = "parking_type is required")
    @JsonProperty("parking_type") ParkingType parkingType,

    @NotNull(message = "State is required")
    ParkingState state
) {
}
