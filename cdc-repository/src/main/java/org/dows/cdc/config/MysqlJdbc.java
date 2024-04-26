package org.dows.cdc.config;

import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.dows.cdc.api.contant.ComContantParam.PREFIX_MAYSQL;


@Component
public class MysqlJdbc {

    // 库表统计系统库
    private final static String SQLDB_SYSTEM = "/information_schema";
    private Connection conn;

    /**
     * url ="jdbc:mysql://192.168.1.60:3309/information_schema"
     *
     * @param url
     * @return
     */
    private String[] getDataaddress(String url) {
        String[] initString = new String[3];
        initString[0] = PREFIX_MAYSQL + url.split("@")[0] + SQLDB_SYSTEM;
        initString[1] = url.split("@")[1].split(":")[0];
        initString[2] = url.split("@")[1].split(":")[1];
        return initString;
    }

    public Connection getConnection(String url) {
        try {
//            Class.forName("com.mysql.jdbc.Driver");
            Class.forName("org.mariadb.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("jdbc.Driver 创建异常");
        }
        String[] address = getDataaddress(url);
        try {
            conn = DriverManager.getConnection(address[0], address[1], address[2]);
        } catch (SQLException e) {
            throw new RuntimeException("jdbc.Connection 数据库连接异常");
        }
        return conn;
    }
}
