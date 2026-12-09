package ru.bridge360.repository;

import ru.bridge360.db.DataAccessException;
import ru.bridge360.domain.Application;
import ru.bridge360.domain.ApplicationStatus;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ApplicationRepository {

    private final DataSource dataSource;

    public ApplicationRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Application insert(Connection connection, Application application) throws SQLException {
        String sql = """
                INSERT INTO applications (vacancy_id, candidate_id, status, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, application.vacancyId());
            statement.setLong(2, application.candidateId());
            statement.setString(3, application.status().dbValue());
            statement.setTimestamp(4, Timestamp.from(application.createdAt()));
            statement.setTimestamp(5, Timestamp.from(application.updatedAt()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("No generated id for application");
                }
                return application.withId(keys.getLong(1));
            }
        }
    }

    public Optional<Application> findById(long id) {
        try (Connection connection = dataSource.getConnection()) {
            return findById(connection, id);
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot find application", exception);
        }
    }

    public Optional<Application> findById(Connection connection, long id) throws SQLException {
        String sql = "SELECT * FROM applications WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    public Optional<Application> findByVacancyAndCandidate(Connection connection, long vacancyId, long candidateId) throws SQLException {
        String sql = "SELECT * FROM applications WHERE vacancy_id = ? AND candidate_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, vacancyId);
            statement.setLong(2, candidateId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    public Optional<Application> findByVacancyId(Connection connection, long vacancyId) throws SQLException {
        String sql = "SELECT * FROM applications WHERE vacancy_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, vacancyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    public List<Application> findByVacancyId(long vacancyId) {
        String sql = "SELECT * FROM applications WHERE vacancy_id = ? ORDER BY id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, vacancyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapList(resultSet);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot find applications for vacancy", exception);
        }
    }

    public List<Application> findByCandidateId(long candidateId) {
        String sql = "SELECT * FROM applications WHERE candidate_id = ? ORDER BY id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, candidateId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapList(resultSet);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot find applications for candidate", exception);
        }
    }

    public List<Application> findAll() {
        String sql = "SELECT * FROM applications ORDER BY id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return mapList(resultSet);
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot find all applications", exception);
        }
    }

    public void updateStatus(Connection connection, long id, ApplicationStatus status) throws SQLException {
        String sql = "UPDATE applications SET status = ?, updated_at = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.dbValue());
            statement.setTimestamp(2, Timestamp.from(java.time.Instant.now()));
            statement.setLong(3, id);
            statement.executeUpdate();
        }
    }

    public boolean existsByVacancyAndCandidate(Connection connection, long vacancyId, long candidateId) throws SQLException {
        String sql = "SELECT 1 FROM applications WHERE vacancy_id = ? AND candidate_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, vacancyId);
            statement.setLong(2, candidateId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public List<Application> findByVacancyIds(List<Long> vacancyIds) {
        if (vacancyIds.isEmpty()) {
            return List.of();
        }
        String sql = "SELECT * FROM applications WHERE vacancy_id IN (" +
                String.join(",", vacancyIds.stream().map(String::valueOf).toList()) +
                ") ORDER BY id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return mapList(resultSet);
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot find applications", exception);
        }
    }

    private List<Application> mapList(ResultSet resultSet) throws SQLException {
        List<Application> list = new ArrayList<>();
        while (resultSet.next()) {
            list.add(map(resultSet));
        }
        return list;
    }

    private Application map(ResultSet resultSet) throws SQLException {
        return new Application(
                resultSet.getLong("id"),
                resultSet.getLong("vacancy_id"),
                resultSet.getLong("candidate_id"),
                ApplicationStatus.fromDb(resultSet.getString("status")),
                resultSet.getTimestamp("created_at").toInstant(),
                resultSet.getTimestamp("updated_at").toInstant());
    }
}
