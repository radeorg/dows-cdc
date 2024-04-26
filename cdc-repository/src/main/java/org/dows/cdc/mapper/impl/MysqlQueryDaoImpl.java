package org.dows.cdc.mapper.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.exceptions.UtilException;
import cn.hutool.core.util.ReflectUtil;
import org.dows.cdc.config.MysqlJdbc;
import org.dows.cdc.entity.ColumnInfo;
import org.dows.cdc.entity.TableInfo;
import org.dows.cdc.mapper.MysqlQueryDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

@Component
public class MysqlQueryDaoImpl implements MysqlQueryDao {

    private final static String VARCHAR = "varchar";
    private final static String EXTRA = "auto_increment";
    private final static String YES = "YES";
    @Autowired
    private MysqlJdbc mysqlJdbc;

    private Statement st;

    private ResultSet rs;

    private Connection conn;

    @Override
    public List<TableInfo> getDataBaseAndTables(String url) {
        conn = mysqlJdbc.getConnection(url);
        List<TableInfo> list = null;
        try {
            st = conn.createStatement();
            // 查询所有数据库表，不要系统库
            String sql = "SELECT TABLE_SCHEMA,TABLE_NAME,TABLE_COMMENT FROM TABLES WHERE TABLE_TYPE != 'SYSTEM VIEW' AND TABLE_TYPE != 'VIEW'";
            rs = st.executeQuery(sql);
            list = getTable(rs);
        } catch (SQLException e) {
            throw new RuntimeException("库->表 查询异常");
        } finally {
            close(conn, st, rs);
        }
        return list;
    }

    @Override
    public List<ColumnInfo> getTableAndColumns(String url, String tableSchema) {
        conn = mysqlJdbc.getConnection(url);
        List<ColumnInfo> list = null;
        try {
            st = conn.createStatement();
            // 查询所有库，所有表 所有列，不需要系统库
            String sql = "SELECT TABLE_NAME,TABLE_SCHEMA,COLUMN_NAME,DATA_TYPE,COLUMN_TYPE,COLUMN_KEY,EXTRA,COLUMN_COMMENT,IS_NULLABLE,NUMERIC_PRECISION,NUMERIC_SCALE FROM COLUMNS WHERE TABLE_SCHEMA ='" + tableSchema + "'";
            rs = st.executeQuery(sql);
            list = getColNames(rs);
        } catch (SQLException e) {
            throw new RuntimeException("表->列 查询异常");
        } finally {
            close(conn, st, rs);
        }
        return list;
    }

    private List<TableInfo> getTable(ResultSet rs) throws SQLException {
        if (rs == null) {
            return null;
        }
        List<TableInfo> list = CollectionUtil.newArrayList();
        while (rs.next()) {
            TableInfo tableInfo = new TableInfo();
            copyResultSetToObject(rs, tableInfo);
            list.add(tableInfo);
        }
        return list;
    }

    /**
     * 表->列 赋值
     */
    private List<ColumnInfo> getColNames(ResultSet rs) {
        if (rs == null) {
            return null;
        }
        List<ColumnInfo> list = CollectionUtil.newArrayList();
        try {
            while (rs.next()) {
                ColumnInfo columnInfo = new ColumnInfo();
                columnInfo.setTableName(rs.getString("TABLE_NAME"));
                columnInfo.setColumnName(rs.getString("COLUMN_NAME"));
                columnInfo.setColumnType(rs.getString("COLUMN_TYPE"));
                columnInfo.setColumnKey(rs.getString("COLUMN_KEY"));
                columnInfo.setAutoIncrement(rs.getString("EXTRA"));
                columnInfo.setDescr(rs.getString("COLUMN_COMMENT"));
                list.add(columnInfo);
            }
        } catch (SQLException e) {
            throw new RuntimeException("列赋值异常");
        }
        return list;
    }

    /**
     * 必须按照顺序对应使用
     * 只提供常用类型int,long,double,boolean,String 拷贝
     */
    private void copyResultSetToObject(ResultSet rs, Object obj) {
        int fieldNum = obj.getClass().getDeclaredFields().length;
        Field[] declaredFields = obj.getClass().getDeclaredFields();
        for (int i = 0; i < declaredFields.length; i++) {
            String string;
            try {
                string = rs.getString(i + 1);
            } catch (SQLException e) {
                throw new RuntimeException("sql结果集取值异常");
            }
            try {
                ReflectUtil.setFieldValue(obj, declaredFields[i], string);
            } catch (UtilException e) {
                throw new RuntimeException("实体类属性赋值异常");
            }

        }

    }

    /**
     * 关闭数据库连接
     */
    private void close(Connection conn, Statement st, ResultSet rs) {
        try {
            if (conn != null) {
                conn.close();
            }
            if (st != null) {
                st.close();
            }
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException e) {
            throw new RuntimeException("数据库关闭异常");
        }
    }

}
