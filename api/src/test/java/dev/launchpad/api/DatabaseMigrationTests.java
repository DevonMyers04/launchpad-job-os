package dev.launchpad.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class DatabaseMigrationTests {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void flywayCreatesUsersAndApplicationsTables() {
        Integer tableCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables " +
                        "WHERE table_schema = 'public' AND table_name IN ('users', 'applications')",
                Integer.class);
        assertThat(tableCount).isEqualTo(2);
    }

    @Test
    void databaseRejectsInvalidApplicationStatus() {
        UUID userId = jdbcTemplate.queryForObject(
                "INSERT INTO users (email, password_hash, display_name) " +
                        "VALUES ('test@example.com', 'not-a-real-hash', 'Test User') RETURNING id",
                UUID.class);

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO applications (user_id, company, role_title, status) " +
                        "VALUES (?, 'Acme', 'Software Engineer', 'BOGUS')", userId))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}