package lk.ijse.drras.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IdGeneratorTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private IdGenerator idGenerator;

    @Test
    void firstIdWhenTableIsEmpty() {
        when(jdbcTemplate.queryForObject(anyString(), eq(String.class), eq("ALT%")))
                .thenThrow(new EmptyResultDataAccessException(1));

        assertThat(idGenerator.generate("alert", "ALT")).isEqualTo("ALT001");
    }

    @Test
    void nextIdAfterLastId() {
        when(jdbcTemplate.queryForObject(anyString(), eq(String.class), eq("ALT%"))).thenReturn("ALT009");

        assertThat(idGenerator.generate("alert", "ALT")).isEqualTo("ALT010");
    }

    @Test
    void wrongTableNameFailsInsteadOfRestartingAt001() {
        when(jdbcTemplate.queryForObject(anyString(), eq(String.class), eq("ALT%")))
                .thenThrow(new BadSqlGrammarException("query", "SELECT id FROM alerts", new SQLException("Table 'drras_db.alerts' doesn't exist")));

        assertThatThrownBy(() -> idGenerator.generate("alerts", "ALT"))
                .isInstanceOf(BadSqlGrammarException.class);
    }
}
