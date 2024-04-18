package dows.cdc.config;

import dows.cdc.model.HostInfo;
import dows.cdc.model.TableRule;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Data
@ConfigurationProperties("dows.cdc")
public class CdcProperties {

    private HostInfo form;

    private HostInfo to;

    private List<TableRule> tables;
}
