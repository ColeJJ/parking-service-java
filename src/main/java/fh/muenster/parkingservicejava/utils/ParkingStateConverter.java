package fh.muenster.parkingservicejava.utils;

import fh.muenster.parkingservicejava.entity.parking.ParkingState;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ParkingStateConverter implements AttributeConverter<ParkingState, String> {

    @Override
    public String convertToDatabaseColumn(final ParkingState state) {
        return state != null ? state.getValue() : null;
    }

    @Override
    public ParkingState convertToEntityAttribute(final String dbData) {
        if (dbData == null) {
            return null;
        }

        for (final ParkingState state : ParkingState.values()) {
            if (state.getValue().equals(dbData)) {
                return state;
            }
        }
        throw new IllegalArgumentException("Unknown value: " + dbData);
    }
}