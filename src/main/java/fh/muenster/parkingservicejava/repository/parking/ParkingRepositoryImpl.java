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
import fh.muenster.parkingservicejava.entity.parking.Parking;
import fh.muenster.parkingservicejava.entity.parking.ParkingModificationRequest;
import fh.muenster.parkingservicejava.entity.parking.ParkingModifyResponse;
import fh.muenster.parkingservicejava.entity.parking.ParkingState;
import fh.muenster.parkingservicejava.entity.parking.ParkingType;

@Repository
public class ParkingRepositoryImpl implements ParkingRepository {

    private final JdbcTemplate jdbc;
    private final AddressRepository addressRepository;

    public ParkingRepositoryImpl(final JdbcTemplate jdbc, final AddressRepository addressRepository) {
        this.jdbc = jdbc;
        this.addressRepository = addressRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Parking> findByNameLikeAndParkingTotal(final String name, final Integer parkingTotal, final String lastCharactersOfName) {
        try {
            return Optional.ofNullable(jdbc.queryForObject("select * from parkings where name = ? or (parking_total = ? and name like ?)", this::mapRowToParking, name, parkingTotal, lastCharactersOfName));
        } catch (final EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Parking> findById(final UUID id) {
        try {
            return Optional.ofNullable(jdbc.queryForObject("select * from parkings where id = ?", this::mapRowToParking, id));
        } catch (final EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Parking> findAll() {
        return jdbc.query("select * from parkings", this::mapRowToParking);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByName(final String name) {
        final Integer count = jdbc.queryForObject("select count(*) from parkings where name = ?", Integer.class, name);
        return count != null && count > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByAddressId(final UUID addressId) {
        final Integer count = jdbc.queryForObject("select count(*) from parkings where address_id = ?", Integer.class, addressId);
        return count != null && count > 0;
    }

    @Override
    public Parking save(final Parking p) {
        final String newId = jdbc.queryForObject("insert into parkings (name, website, state, parking_type, parking_total, address_id) values (?,?,?::parking_state,?::parking_type,?, ?) returning id", String.class, p.getName(), p.getWebsite(), p.getState().getValue(), p.getParkingType().getValue(), p.getParkingTotal(), p.getAddress().getId());
        p.setId(UUID.fromString(Objects.requireNonNull(newId)));

        return p;
    }

    @Override
    public ParkingModifyResponse update(final UUID id, final ParkingModificationRequest req) {
        return jdbc.queryForObject("update parkings set name = ?, website = ?, parking_total = ?, parking_type = ?::parking_type, state = ?::parking_state where id = ? returning id, name, website, parking_total, parking_type, state", this::mapRowToParkingModifyResponse, req.name(), req.website(), req.parkingTotal(), req.parkingType().getValue(), req.state().getValue(), id);
    }

    @Override
    public void updateState(final ParkingState state, final UUID id) {
        jdbc.update("update parkings set state = ?::parking_state where id = ?", state.getValue(), id);
    }

    @Override
    public void deleteById(final UUID id) {
        jdbc.update("delete from parkings where id = ?", id);
    }

    private Parking mapRowToParking(final ResultSet rs, final int rowNum) throws SQLException {
        final Parking p = new Parking();
        p.setId(UUID.fromString(rs.getString("id")));
        p.setState(Objects.equals(rs.getString("state"), "open") ? ParkingState.Open : ParkingState.Closed);
        p.setParkingTotal(rs.getInt("parking_total"));
        p.setParkingType(Objects.equals(rs.getString("parking_type"), "parking_space") ? ParkingType.ParkingSpace : ParkingType.ParkingGarage);
        p.setName(rs.getString("name"));
        p.setWebsite(rs.getString("website"));

        if (rs.getString("address_id") != null) {
            final Optional<Address> aOpt = addressRepository.findById(UUID.fromString(rs.getString("address_id")));
            aOpt.ifPresent(p::setAddress);
        }

        return p;
    }

    private ParkingModifyResponse mapRowToParkingModifyResponse(final ResultSet rs, final int rowNum) throws SQLException {
        final ParkingModifyResponse p = new ParkingModifyResponse();
        p.setId(UUID.fromString(rs.getString("id")));
        p.setState(Objects.equals(rs.getString("state"), "open") ? ParkingState.Open : ParkingState.Closed);
        p.setParkingTotal(rs.getInt("parking_total"));
        p.setParkingType(Objects.equals(rs.getString("parking_type"), "parking_space") ? ParkingType.ParkingSpace : ParkingType.ParkingGarage);
        p.setName(rs.getString("name"));
        p.setWebsite(rs.getString("website"));

        return p;
    }
}
