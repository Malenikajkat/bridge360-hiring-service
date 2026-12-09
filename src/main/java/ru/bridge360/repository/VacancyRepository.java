package ru.bridge360.repository;

import ru.bridge360.db.DataAccessException;
import ru.bridge360.domain.Vacancy;
import ru.bridge360.domain.VacancyStatus;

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

public final class VacancyRepository {

    private final DataSource dataSource;

    public VacancyRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Vacancy insert(Connection connection, Vacancy vacancy) throws SQLException {
        String sql = """
                INSERT INTO vacancies
                    (company_id, title, specialization, min_experience_years, salary_budget_max, status, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, vacancy.companyId());
            statement.setString(2, vacancy.title());
            statement.setString(3, vacancy.specialization());
            statement.setInt(4, vacancy.minExperienceYears());
            statement.setBigDecimal(5, vacancy.salaryBudgetMax());
            statement.setString(6, vacancy.status().dbValue());
            statement.setTimestamp(7, Timestamp.from(vacancy.createdAt()));
            statement.setTimestamp(8, Timestamp.from(vacancy.updatedAt()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("No generated id for vacancy");
                }
                return vacancy.withId(keys.getLong(1));
            }
        }
    }

    public Optional<Vacancy> findById(long id) {
        try (Connection connection = dataSource.getConnection()) {
            return findById(connection, id);
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot find vacancy", exception);
        }
    }

    public Optional<Vacancy> findById(Connection connection, long id) throws SQLException {
        return find(connection, id, false);
    }

    public Optional<Vacancy> findByIdForUpdate(Connection connection, long id) throws SQLException {
        return find(connection, id, true);
    }

    private Optional<Vacancy> find(Connection connection, long id, boolean forUpdate) throws SQLException {
        String sql = "SELECT * FROM vacancies WHERE id = ?" + (forUpdate ? " FOR UPDATE" : "");
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    public List<Vacancy> findAll() {
        String sql = "SELECT * FROM vacancies ORDER BY id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return mapList(resultSet);
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot find all vacancies", exception);
        }
    }

    public List<Vacancy> findByCompanyId(long companyId) {
        String sql = "SELECT * FROM vacancies WHERE company_id = ? ORDER BY id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, companyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapList(resultSet);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot find vacancies for company", exception);
        }
    }

    public void updateStatus(Connection connection, long id, VacancyStatus status) throws SQLException {
        String sql = "UPDATE vacancies SET status = ?, updated_at = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.dbValue());
            statement.setTimestamp(2, Timestamp.from(java.time.Instant.now()));
            statement.setLong(3, id);
            statement.executeUpdate();
        }
    }

    private List<Vacancy> mapList(ResultSet resultSet) throws SQLException {
        List<Vacancy> list = new ArrayList<>();
        while (resultSet.next()) {
            list.add(map(resultSet));
        }
        return list;
    }

    private Vacancy map(ResultSet resultSet) throws SQLException {
        return new Vacancy(
                resultSet.getLong("id"),
                resultSet.getLong("company_id"),
                resultSet.getString("title"),
                resultSet.getString("specialization"),
                resultSet.getInt("min_experience_years"),
                resultSet.getBigDecimal("salary_budget_max"),
                VacancyStatus.fromDb(resultSet.getString("status")),
                resultSet.getTimestamp("created_at").toInstant(),
                resultSet.getTimestamp("updated_at").toInstant());
    }
}
