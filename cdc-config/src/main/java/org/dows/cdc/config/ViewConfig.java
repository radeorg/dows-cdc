package org.dows.cdc.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.annotation.PostConstruct;
import org.dows.cdc.api.JdbcTemplateContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class ViewConfig {

    @Autowired
    private MultipleDatasource multipleDatasource;

    @PostConstruct
    public void init() {
        multipleDatasource.getDatasources().forEach((k, v) -> {

            DataSource dataSource = new HikariDataSource(v);
            JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
            JdbcTemplateContext.putJdbcTemplate(k, jdbcTemplate);

        });
    }

}
