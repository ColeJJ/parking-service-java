package fh.muenster.parkingservicejava.repository.parking;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import fh.muenster.parkingservicejava.entity.parking.Address;

@Repository
public class AddressRepositoryImpl implements AddressRepository {
    private final JdbcTemplate jdbc;

    public AddressRepositoryImpl(final JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Address> findByLatitudeAndLongitude(final double lat, final double lon) {
        try {
            final Address a = jdbc.queryForObject("select * from addresses where latitude = ? and longitude = ?", this::mapRowToAddress, lat, lon);
            return Optional.ofNullable(a);
        } catch (final EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Address> findAll() {
        return jdbc.query("select * from addresses", this::mapRowToAddress);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Address> findById(final UUID id) {
        try {
            final Address a = jdbc.queryForObject("select * from addresses where id = ?", this::mapRowToAddress, id);
            return Optional.ofNullable(a);
        } catch (final EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public Address save(final Address address) {
        final String id = jdbc.queryForObject("insert into addresses (longitude, latitude) values (?, ?) returning id", String.class, address.getLongitude(), address.getLatitude());
        address.setId(UUID.fromString(Objects.requireNonNull(id)));

        return address;
    }

    private Address mapRowToAddress(final ResultSet rs, final int rowNum) throws SQLException {
        final Address a = new Address();
        a.setId(UUID.fromString(rs.getString("id")));
        a.setLongitude(rs.getDouble("longitude"));
        a.setLatitude(rs.getDouble("latitude"));

        return a;
    }
}
