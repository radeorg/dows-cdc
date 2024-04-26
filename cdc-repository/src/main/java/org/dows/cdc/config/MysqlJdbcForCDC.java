package org.dows.cdc.config;

import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.dows.cdc.api.contant.ComContantParam.PREFIX_MAYSQL;

@Component
public class MysqlJdbcForCDC {

    // 库表统计系统库
    private final static String SQLDB_SYSTEM = "/information_schema?characterEncoding=utf8&useSSL=false&serverTimezone=GMT";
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
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("jdbc.Driver 创建失败");
        }
        String[] address = getDataaddress(url);
        try {
            conn = DriverManager.getConnection(address[0], address[1], address[2]);
            conn.setAutoCommit(false);
        } catch (SQLException e) {
            throw new RuntimeException("jdbc.Connection 数据库连接失败" + e.getMessage());
        }
        return conn;
    }
}
