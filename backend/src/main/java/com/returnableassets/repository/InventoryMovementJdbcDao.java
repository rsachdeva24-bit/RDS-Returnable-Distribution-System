package com.returnableassets.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;

/**
 * Direct JDBC read model for the inventory ledger.  Writes and balance calculations
 * deliberately remain in ApplicationService and the JPA repositories.
 */
@Repository
public class InventoryMovementJdbcDao {
    private static final Logger log = LoggerFactory.getLogger(InventoryMovementJdbcDao.class);
    private static final String HISTORY_SQL = """
            SELECT id, asset_type_id, movement_type, quantity, related_reference, reason, timestamp
            FROM inventory_movement
            WHERE asset_type_id = ?
            ORDER BY timestamp ASC, id ASC
            """;

    private final DataSource dataSource;

    public InventoryMovementJdbcDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<InventoryMovementHistory> findByAssetId(Long assetId) {
        Connection connection = DataSourceUtils.getConnection(dataSource);
        try (PreparedStatement statement = connection.prepareStatement(HISTORY_SQL)) {
            statement.setLong(1, assetId);
            try (ResultSet results = statement.executeQuery()) {
                List<InventoryMovementHistory> history = new ArrayList<>();
                while (results.next()) {
                    Timestamp timestamp = results.getTimestamp("timestamp");
                    history.add(new InventoryMovementHistory(
                            results.getLong("id"),
                            results.getLong("asset_type_id"),
                            results.getString("movement_type"),
                            results.getInt("quantity"),
                            results.getString("related_reference"),
                            results.getString("reason"),
                            timestamp == null ? null : timestamp.toInstant()));
                }
                return history;
            }
        } catch (SQLException exception) {
            log.error("Unable to read inventory movement history for asset {}", assetId, exception);
            throw new DataRetrievalFailureException("Unable to retrieve inventory movement history", exception);
        } finally {
            // Releases non-transactional connections and leaves transaction-bound ones to Spring.
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }
}
