package fh.muenster.parkingservicejava.utils;

import fh.muenster.parkingservicejava.entity.parking.ParkingType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ParkingTypeConverter implements AttributeConverter<ParkingType, String> {

    @Override
    public String convertToDatabaseColumn(final ParkingType type) {
        return type != null ? type.getValue() : null;
    }

    @Override
    public ParkingType convertToEntityAttribute(final String dbData) {
        if (dbData == null) {
            return null;
        }

        for (final ParkingType type : ParkingType.values()) {
            if (type.getValue().equals(dbData)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown value: " + dbData);
    }
}