package ru.bridge360.repository;

import ru.bridge360.db.DataAccessException;
import ru.bridge360.domain.RelocationItem;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public final class RelocationRepository {

    private final DataSource dataSource;

    public RelocationRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void insert(Connection connection, RelocationItem item) throws SQLException {
        String sql = """
                INSERT INTO relocation_items (application_id, item_name, completed, completed_at)
                VALUES (?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, item.applicationId());
            statement.setString(2, item.itemName());
            statement.setBoolean(3, item.completed());
            statement.setTimestamp(4, item.completedAt() != null ? Timestamp.from(item.completedAt()) : null);
            statement.executeUpdate();
        }
    }

    public List<RelocationItem> findByApplicationId(long applicationId) {
        String sql = "SELECT * FROM relocation_items WHERE application_id = ? ORDER BY id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, applicationId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapList(resultSet);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot find relocation items", exception);
        }
    }

    public void updateCompleted(Connection connection, long applicationId, String itemName, boolean completed) throws SQLException {
        String sql = "UPDATE relocation_items SET completed = ?, completed_at = ? WHERE application_id = ? AND item_name = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, completed);
            statement.setTimestamp(2, completed ? Timestamp.from(java.time.Instant.now()) : null);
            statement.setLong(3, applicationId);
            statement.setString(4, itemName);
            statement.executeUpdate();
        }
    }

    private List<RelocationItem> mapList(ResultSet resultSet) throws SQLException {
        List<RelocationItem> list = new ArrayList<>();
        while (resultSet.next()) {
            list.add(map(resultSet));
        }
        return list;
    }

    private RelocationItem map(ResultSet resultSet) throws SQLException {
        return new RelocationItem(
                resultSet.getLong("id"),
                resultSet.getLong("application_id"),
                resultSet.getString("item_name"),
                resultSet.getBoolean("completed"),
                resultSet.getTimestamp("completed_at") != null ? resultSet.getTimestamp("completed_at").toInstant() : null);
    }
}
