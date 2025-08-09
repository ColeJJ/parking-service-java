package fh.muenster.parkingservicejava.repository.capacity;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import fh.muenster.parkingservicejava.entity.capacity.Capacity;

@Repository
public class CapacityRepositoryImpl implements CapacityRepository {

    private final JdbcTemplate jdbc;

    public CapacityRepositoryImpl(@Qualifier("capacityJdbcTemplate") final JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Capacity> findAllOrderByTimestampDesc() {
        return jdbc.query("select * from capacities order by timestamp desc", (rs, rowNum) -> mapRowToCapacity(rs));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Capacity> findLatestByParkingId(final UUID parkingId) {
        try {
            final Capacity c = jdbc.queryForObject("select * from capacities where parking_id = ? order by timestamp desc limit 1", (rs, NumRow) -> mapRowToCapacity(rs), parkingId);
            return Optional.ofNullable(c);
        } catch (final EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Capacity> findByLatestTrue() {
        return jdbc.query("select * from capacities where latest = true", (rs, rowNum) -> mapRowToCapacity(rs));
    }

    @Override
    public void resetLatest() {
        jdbc.update("update capacities set latest = false where latest = true");
    }

    @Override
    public void save(final Capacity capacity) {
        jdbc.update("insert into capacities (parking_id, name, parking_free, timestamp, latest) values (?,?,?,?,?)", capacity.getParkingId(), capacity.getName(), capacity.getParkingFree(), capacity.getTimestamp(), capacity.isLatest());
    }

    private Capacity mapRowToCapacity(final ResultSet rs) throws SQLException {
        final Capacity capacity = new Capacity();
        capacity.setId(UUID.fromString(rs.getString("id")));
        capacity.setName(rs.getString("name"));
        capacity.setParkingFree(rs.getInt("parking_free"));
        capacity.setParkingId(UUID.fromString(rs.getString("parking_id")));
        capacity.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
        capacity.setLatest(rs.getBoolean("latest"));
        return capacity;
    }
}
