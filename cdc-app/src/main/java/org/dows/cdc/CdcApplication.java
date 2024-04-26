package org.dows.cdc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author
 * @description
 * @date 2024年2月26日 上午9:44:35
 */
@SpringBootApplication(scanBasePackages = {"org.dows.framework", "org.dows.cdc"})
public class CdcApplication {
    public static void main(String[] args) {
        SpringApplication.run(CdcApplication.class, args);
    }
}

