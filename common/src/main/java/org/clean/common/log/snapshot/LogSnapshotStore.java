package org.clean.common.log.snapshot;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 修改前后快照的数据读取工具
 * 直接从数据库按主键查询整行数据，供操作日志做前后比对。
 */
@Slf4j
@Component
public class LogSnapshotStore {

    /**
     * 单个字段值最大长度，避免大文本把日志撑爆
     */
    private static final int MAX_VALUE_LENGTH = 500;

    /**
     * 敏感字段：命中后不记录真实值
     */
    private static final String[] SENSITIVE_KEYS = {
            "password", "passwd", "salt", "secret", "token", "private_key", "access_key", "sign_key"
    };

    private final JdbcTemplate jdbcTemplate;

    public LogSnapshotStore(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    /**
     * 按主键查询整行数据；不存在或查询失败时返回 null
     */
    public Map<String, Object> load(String table, String pkColumn, Object pkValue) {
        if (!isSafeIdentifier(table) || !isSafeIdentifier(pkColumn) || pkValue == null) {
            return null;
        }
        try {
            Map<String, Object> row = jdbcTemplate.queryForMap(
                    "SELECT * FROM `" + table + "` WHERE `" + pkColumn + "` = ?", pkValue);
            Map<String, Object> result = new LinkedHashMap<>();
            row.forEach((key, value) -> result.put(toCamelCase(key), sanitize(key, value)));
            return result;
        } catch (EmptyResultDataAccessException e) {
            return null;
        } catch (Exception e) {
            log.warn("读取修改前快照失败：table={}, pk={}", table, pkValue, e);
            return null;
        }
    }

    private Object sanitize(String column, Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof byte[]) {
            return "[binary]";
        }
        if (value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime().toString().replace('T', ' ');
        }
        if (value instanceof java.sql.Date || value instanceof java.sql.Time
                || value instanceof java.time.temporal.Temporal) {
            return value.toString();
        }
        if (value instanceof String text) {
            if (isSensitive(column)) {
                return "******";
            }
            return text.length() > MAX_VALUE_LENGTH ? text.substring(0, MAX_VALUE_LENGTH) + "..." : text;
        }
        return value;
    }

    private boolean isSensitive(String column) {
        String lower = column.toLowerCase();
        for (String key : SENSITIVE_KEYS) {
            if (lower.contains(key)) {
                return true;
            }
        }
        return false;
    }

    private String toCamelCase(String column) {
        StringBuilder sb = new StringBuilder(column.length());
        boolean upperNext = false;
        for (char c : column.toCharArray()) {
            if (c == '_') {
                upperNext = true;
            } else if (upperNext) {
                sb.append(Character.toUpperCase(c));
                upperNext = false;
            } else {
                sb.append(Character.toLowerCase(c));
            }
        }
        return sb.toString();
    }

    private boolean isSafeIdentifier(String name) {
        return name != null && name.matches("[A-Za-z0-9_]+");
    }
}
