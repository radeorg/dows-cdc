package com.shdy.user;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * @description: </br>
 * @author: lait.zhang@gmail.com
 * @date: 3/20/2024 10:41 AM
 * @history: </br>
 * <author>      <time>      <version>    <desc>
 * 修改人姓名      修改时间        版本号       描述
 */
@Configuration
@ComponentScan(basePackages = {"org.dows.cdc.mapper", "org.dows.cdc.repository",
        "org.dows.cdc.config", "org.dows.cdc.biz", "org.dows.cdc.handler", "org.dows.cdc.rest.user"})
public class CdcUserAutoConfig {
}

