package org.dows.cdc.config;


import com.zaxxer.hikari.HikariConfig;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@ConfigurationProperties(prefix = "dows.view")
@Data
public class MultipleDatasource {

    Map<String,HikariConfig> datasources;
}
