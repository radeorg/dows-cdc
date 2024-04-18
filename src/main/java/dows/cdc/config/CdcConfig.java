package dows.cdc.config;

import dows.cdc.model.HostInfo;
import dows.cdc.model.JdbcTemplateContext;
import dows.cdc.model.TableRule;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.util.List;

import static dows.cdc.contant.ComContantParam.PREFIX_MAYSQL;

@EnableConfigurationProperties(CdcProperties.class)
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
        String formHost = form.getHost().substring(0,form.getHost().indexOf(":"));
        String toHost = to.getHost().substring(0,to.getHost().indexOf(":"));
        JdbcTemplateContext.putJdbcTemplate(formHost, formJdbcTemplate);
        JdbcTemplateContext.putJdbcTemplate(toHost, toJdbcTemplate);
    }

    private DataSource getDataSource(HostInfo hostInfo) {
        DataSource dataSource = DataSourceBuilder.create()
                .url(PREFIX_MAYSQL+hostInfo.getHost())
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

