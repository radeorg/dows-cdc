package org.dows.cdc.entity;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class JdbcTemplateContext {

    private static final Map<String, JdbcTemplate> JDBC_TEMPLATE_MAP = new ConcurrentHashMap<>();


    public static JdbcTemplate getJdbcTemplate(String host) {
        return JDBC_TEMPLATE_MAP.get(host);
    }

    public static void putJdbcTemplate(String host, JdbcTemplate jdbcTemplate) {
        JDBC_TEMPLATE_MAP.put(host, jdbcTemplate);
    }
}
