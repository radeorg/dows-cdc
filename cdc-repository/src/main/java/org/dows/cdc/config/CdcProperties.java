package org.dows.cdc.config;

import lombok.Data;
import org.dows.cdc.entity.HostInfo;
import org.dows.cdc.entity.TableRule;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Data
@ConditionalOnProperty(prefix = "dows.cdc", havingValue = "enable")
@ConfigurationProperties("dows.cdc")
public class CdcProperties {

    private boolean enable;

    private HostInfo form;

    private HostInfo to;

    private List<TableRule> tables;
}
