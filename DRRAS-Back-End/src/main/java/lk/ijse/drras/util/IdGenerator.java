package lk.ijse.drras.util;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IdGenerator {

    private final JdbcTemplate jdbcTemplate;

    //tableName must be the physical table name (Hibernate default: singular snake_case, e.g. AidPackage -> aid_package).
    //Only pass constants: the name is concatenated into the SQL.
    public String generate(String tableName, String prefix) {

        String sql = "SELECT id FROM " + tableName +
                " WHERE id LIKE ? " +
                " ORDER BY CAST(SUBSTRING(id, " + (prefix.length() + 1) + ") AS UNSIGNED) DESC LIMIT 1";

        String lastId;

        try {
            lastId = jdbcTemplate.queryForObject(sql, String.class, prefix + "%");
        } catch (EmptyResultDataAccessException e) {
            return prefix + "001";
        }

        int number = Integer.parseInt(lastId.substring(prefix.length()));
        number++;

        return prefix + String.format("%03d", number);
    }
}
