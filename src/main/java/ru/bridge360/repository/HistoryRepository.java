package ru.bridge360.repository;

import ru.bridge360.db.DataAccessException;
import ru.bridge360.domain.ApplicationHistory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public final class HistoryRepository {

    private final DataSource dataSource;

    public HistoryRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void insert(Connection connection, ApplicationHistory history) throws SQLException {
        String sql = """
                INSERT INTO application_history (application_id, from_status, to_status, role, reason, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, history.applicationId());
            statement.setString(2, history.fromStatus());
            statement.setString(3, history.toStatus());
            statement.setString(4, history.role());
            statement.setString(5, history.reason());
            statement.setTimestamp(6, Timestamp.from(history.createdAt()));
            statement.executeUpdate();
        }
    }

    public List<ApplicationHistory> findByApplicationId(long applicationId) {
        String sql = "SELECT * FROM application_history WHERE application_id = ? ORDER BY created_at";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, applicationId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapList(resultSet);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot find history", exception);
        }
    }

    private List<ApplicationHistory> mapList(ResultSet resultSet) throws SQLException {
        List<ApplicationHistory> list = new ArrayList<>();
        while (resultSet.next()) {
            list.add(map(resultSet));
        }
        return list;
    }

    private ApplicationHistory map(ResultSet resultSet) throws SQLException {
        return new ApplicationHistory(
                resultSet.getLong("id"),
                resultSet.getLong("application_id"),
                resultSet.getString("from_status"),
                resultSet.getString("to_status"),
                resultSet.getString("role"),
                resultSet.getString("reason"),
                resultSet.getTimestamp("created_at").toInstant());
    }
}
