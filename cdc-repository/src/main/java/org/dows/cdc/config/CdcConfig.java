package org.dows.cdc.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.dows.cdc.entity.HostInfo;
import org.dows.cdc.entity.JdbcTemplateContext;
import org.dows.cdc.entity.TableRule;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.util.List;

import static org.dows.cdc.api.contant.ComContantParam.PREFIX_MAYSQL;

@EnableConfigurationProperties(CdcProperties.class)
@ConditionalOnBean(CdcProperties.class)
@Configuration
@RequiredArgsConstructor
public class CdcConfig {

    private final CdcProperties cdcProperties;


    @PostConstruct
    public void init() {
        HostInfo form = cdcProperties.getForm();
        HostInfo to = cdcProperties.getTo();
        DataSource formDataSource = getDataSource(form);
        DataSource toDataSource = getDataSource(to);
        JdbcTemplate formJdbcTemplate = new JdbcTemplate(formDataSource);
        JdbcTemplate toJdbcTemplate = new JdbcTemplate(toDataSource);
        String formHost = form.getHost().substring(0, form.getHost().indexOf(":"));
        String toHost = to.getHost().substring(0, to.getHost().indexOf(":"));
        JdbcTemplateContext.putJdbcTemplate(formHost, formJdbcTemplate);
        JdbcTemplateContext.putJdbcTemplate(toHost, toJdbcTemplate);
    }

    private DataSource getDataSource(HostInfo hostInfo) {
        DataSource dataSource = DataSourceBuilder.create()
                .url(PREFIX_MAYSQL + hostInfo.getHost())
                .username(hostInfo.getUsername())
                .password(hostInfo.getPassword())
                .driverClassName(hostInfo.getDriverClassName())
                .build();
        return dataSource;
    }

    public List<TableRule> takeTables() {
        return cdcProperties.getTables();
    }
}

