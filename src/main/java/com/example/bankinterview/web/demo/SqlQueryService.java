package com.example.bankinterview.web.demo;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class SqlQueryService {

    private static final Pattern SELECT_PREFIX =
            Pattern.compile("^\\s*SELECT\\s+", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private static final String[] FORBIDDEN = {
            "INSERT", "UPDATE", "DELETE", "DROP", "ALTER", "TRUNCATE", "MERGE", "CALL"
    };

    private final JdbcTemplate jdbcTemplate;

    public SqlQueryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public SqlQueryResult execute(String sql) {
        validate(sql);
        return jdbcTemplate.query(
                sql,
                rs -> {
                    ResultSetMetaData meta = rs.getMetaData();
                    int n = meta.getColumnCount();
                    List<String> columns = new ArrayList<>(n);
                    for (int i = 1; i <= n; i++) {
                        columns.add(meta.getColumnLabel(i));
                    }
                    List<Map<String, Object>> rows = new ArrayList<>();
                    while (rs.next()) {
                        Map<String, Object> row = new LinkedHashMap<>();
                        for (int i = 1; i <= n; i++) {
                            row.put(columns.get(i - 1), rs.getObject(i));
                        }
                        rows.add(row);
                    }
                    return new SqlQueryResult(columns, rows);
                });
    }

    void validate(String sql) {
        if (sql == null || sql.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "SQL must not be empty");
        }
        String trimmed = sql.trim();
        if (!SELECT_PREFIX.matcher(trimmed).find()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only SELECT statements are allowed");
        }
        if (trimmed.contains(";")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Semicolons are not allowed");
        }
        if (trimmed.contains("--")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "SQL comments are not allowed");
        }
        if (trimmed.contains("/*")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Block comments are not allowed");
        }
        String upper = trimmed.toUpperCase(Locale.ROOT);
        for (String bad : FORBIDDEN) {
            if (upper.contains(bad)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Forbidden keyword in SQL: " + bad);
            }
        }
    }
}
