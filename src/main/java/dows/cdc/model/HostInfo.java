package dows.cdc.model;

import lombok.Data;

@Data
public class HostInfo {

    private String host;
    private String port;
    private String username;
    private String password;
    private String driverClassName;
}
