package ru.bridge360.repository;

import ru.bridge360.db.DataAccessException;
import ru.bridge360.domain.Candidate;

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

public final class CandidateRepository {

    private final DataSource dataSource;

    public CandidateRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Candidate insert(Connection connection, Candidate candidate) throws SQLException {
        String sql = """
                INSERT INTO candidates (name, specialization, experience_years, salary_expectation, created_at)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, candidate.name());
            statement.setString(2, candidate.specialization());
            statement.setInt(3, candidate.experienceYears());
            statement.setBigDecimal(4, candidate.salaryExpectation());
            statement.setTimestamp(5, Timestamp.from(candidate.createdAt()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("No generated id for candidate");
                }
                return candidate.withId(keys.getLong(1));
            }
        }
    }

    public Optional<Candidate> findById(long id) {
        try (Connection connection = dataSource.getConnection()) {
            String sql = "SELECT * FROM candidates WHERE id = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
                }
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot find candidate", exception);
        }
    }

    public List<Candidate> findAll() {
        String sql = "SELECT * FROM candidates ORDER BY id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return mapList(resultSet);
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot find all candidates", exception);
        }
    }

    public boolean isProposedToCompany(long candidateId, long companyId) {
        String sql = """
                SELECT COUNT(*) > 0 FROM applications a
                JOIN vacancies v ON a.vacancy_id = v.id
                WHERE a.candidate_id = ? AND v.company_id = ?
                AND a.status IN ('proposed', 'accepted', 'rejected', 'offer_confirmed', 'started')
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, candidateId);
            statement.setLong(2, companyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getBoolean(1);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot check candidate proposal", exception);
        }
    }

    private List<Candidate> mapList(ResultSet resultSet) throws SQLException {
        List<Candidate> list = new ArrayList<>();
        while (resultSet.next()) {
            list.add(map(resultSet));
        }
        return list;
    }

    private Candidate map(ResultSet resultSet) throws SQLException {
        return new Candidate(
                resultSet.getLong("id"),
                resultSet.getString("name"),
                resultSet.getString("specialization"),
                resultSet.getInt("experience_years"),
                resultSet.getBigDecimal("salary_expectation"),
                resultSet.getTimestamp("created_at").toInstant());
    }
}
