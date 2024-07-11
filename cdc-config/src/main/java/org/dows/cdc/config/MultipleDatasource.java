package org.dows.cdc.config;


import com.zaxxer.hikari.HikariConfig;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

//@Component
@ConfigurationProperties(prefix = "dows.depends")
@Data
public class MultipleDatasource {

    private Map<String, HikariConfig> datasource;
}
