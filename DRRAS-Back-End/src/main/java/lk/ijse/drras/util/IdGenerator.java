package lk.ijse.drras.util;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IdGenerator {

    private final JdbcTemplate jdbcTemplate;

    public String generate(String tableName, String prefix) {

        String sql = "SELECT id FROM " + tableName +
                " WHERE id LIKE '" + prefix + "%' " +
                " ORDER BY CAST(SUBSTRING(id, " + (prefix.length() + 1) + ") AS UNSIGNED) DESC LIMIT 1";

        String lastId = null;

        try {
            lastId = jdbcTemplate.queryForObject(sql, String.class);
        } catch (Exception ignored) {}

        if (lastId == null) {
            return prefix + "001";
        }

        int number = Integer.parseInt(lastId.substring(prefix.length()));
        number++;

        return prefix + String.format("%03d", number);
    }
}