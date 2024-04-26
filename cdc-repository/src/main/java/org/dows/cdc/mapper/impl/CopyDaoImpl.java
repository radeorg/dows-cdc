package org.dows.cdc.mapper.impl;

import cn.hutool.core.collection.CollectionUtil;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.dows.cdc.config.MysqlJdbcForCDC;
import org.dows.cdc.entity.DomainId;
import org.dows.cdc.entity.JdbcTemplateContext;
import org.dows.cdc.mapper.CopyDao;
import org.dows.cdc.utils.CopyUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.dows.cdc.api.contant.ComContantParam.COMMA;
import static org.dows.cdc.api.contant.ComContantParam.ID_INSEX;


@Component
@RequiredArgsConstructor
public class CopyDaoImpl implements CopyDao {

    private final MysqlJdbcForCDC mysqlJdbc;

    private Statement st;

    private ResultSet rs;

    private Connection conn;

    private String url = "127.0.0.1:3306@root:ascent";

    /**
     * 查询表数据
     */
    @Override
    public List<List<Object>> queryTableValue(String columnArray, String dataBaseTableName, DomainId doMainId) {
        conn = mysqlJdbc.getConnection(url);
        List<List<Object>> result = null;
        try {
            st = conn.createStatement();
            // 查询当前表所有列，不需要系统库
            String sql = "SELECT " + columnArray + " FROM " + dataBaseTableName
                    + " WHERE deleted=0 AND "
                    + doMainId.getColumnName() + "=" + doMainId.getOldId() +
                    " ORDER BY " + CopyUtils.getSecondName(dataBaseTableName) + ID_INSEX + " ASC";
            System.out.println(sql);
            rs = st.executeQuery(sql);
            result = resultTableValue(columnArray, rs);
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } finally {
            close(conn, st, rs);
        }
        return result;
    }

    @Override
    public List<List<Object>> queryTableValues(String columnArray, String dataBaseTableName, DomainId doMainId, String formHost) {
        JdbcTemplate jdbcTemplate = JdbcTemplateContext.getJdbcTemplate(formHost);
        List<List<Object>> result = null;
//        if (CollectionUtils.isEmpty(doMainId.getOldValues())) {
//            throw new CDCException("查询"+dataBaseTableName+"表数据,非法入参");
//        }
        // 查询当前表所有列，不需要系统库
        String sql = "SELECT " + columnArray + " FROM " + dataBaseTableName
                + " WHERE deleted=0 AND "
                + doMainId.getColumnName() + " IN (" + doMainId.getOldId() +
                ") ORDER BY " + CopyUtils.getSecondName(dataBaseTableName) + ID_INSEX + " ASC";
        System.out.println(sql);
        SqlRowSet sqlRowSet = jdbcTemplate.queryForRowSet(sql);
        result = resultTableValue(columnArray, sqlRowSet);
        return result;
    }

    /**
     * @param columnArray
     * @param dataBaseTableName
     * @param id
     * @param pid
     * @param pidValue
     * @return
     */
    @Override
    @SneakyThrows
    public List<List<Object>> queryTableValuesByPid(String columnArray, String dataBaseTableName, String id,
                                                    String pid, String pidValue, String formHost) {
        JdbcTemplate jdbcTemplate = JdbcTemplateContext.getJdbcTemplate(formHost);
        List<List<Object>> result = null;
        String sql = "SELECT " + columnArray + " FROM ("
                + "SELECT t1.*, IF ( FIND_IN_SET( " + pid + ", @pids ) > 0, @pids := CONCAT( @pids, ',', " + id
                + " ), '0' ) AS is_child" + " FROM " + dataBaseTableName
                + " AS t1,( SELECT @pids := '" + pidValue + "' ) AS t2 ORDER BY t1." + id + " ASC"
                + ") t3 WHERE is_child != '0'";
        SqlRowSet sqlRowSet = jdbcTemplate.queryForRowSet(sql);
        result = resultTableValue(columnArray, sqlRowSet);
        return result;
    }

    @Override
    public String columnListByTableName(String dataBaseTableName, String formHost) {
        JdbcTemplate jdbcTemplate = JdbcTemplateContext.getJdbcTemplate(formHost);
        StringBuilder columnArray = new StringBuilder();
        // 查询当前表所有列，不需要系统库
        String sql = "SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_NAME='"
                + CopyUtils.getSecondName(dataBaseTableName) + "' AND TABLE_SCHEMA='"
                + CopyUtils.getFirstName(dataBaseTableName) + "' ORDER BY ORDINAL_POSITION ASC";

        SqlRowSet sqlRowSet = jdbcTemplate.queryForRowSet(sql);
//			System.out.println(sql);
        while (sqlRowSet.next()) {
            columnArray.append(sqlRowSet.getString("COLUMN_NAME")).append(COMMA);
        }
        return columnArray.substring(0, columnArray.toString().lastIndexOf(COMMA));
    }

    @Override
    public Set<String> queryDomainId(String sql, String formHost) {
        JdbcTemplate jdbcTemplate = JdbcTemplateContext.getJdbcTemplate(formHost);
        SqlRowSet sqlRowSet = jdbcTemplate.queryForRowSet(sql);
        Set<String> idSet = new HashSet<>();
        while (sqlRowSet.next()) {
            idSet.add(sqlRowSet.getString(0));
        }
        return idSet;
    }

    /**
     * 表数据
     *
     * @param columnArray
     * @param sqlRowSet
     * @return
     * @throws SQLException
     */
    private List<List<Object>> resultTableValue(String columnArray, SqlRowSet sqlRowSet) {
        if (sqlRowSet == null) {
            return null;
        }
        List<List<Object>> list = CollectionUtil.newArrayList();
        String[] colArray = columnArray.split(",");
        while (sqlRowSet.next()) {
            List<Object> rowList = CollectionUtil.newArrayList();
            for (int i = 0; i < colArray.length; i++) {
                rowList.add(sqlRowSet.getObject(colArray[i]));
            }
            list.add(rowList);
        }
        return list;
    }

    private List<List<Object>> resultTableValue(String columnArray, ResultSet rs) throws SQLException {
        if (rs == null) {
            return null;
        }
        List<List<Object>> list = CollectionUtil.newArrayList();
        String[] colArray = columnArray.split(",");
        while (rs.next()) {
            List<Object> rowList = CollectionUtil.newArrayList();
            for (int i = 0; i < colArray.length; i++) {
                rowList.add(rs.getObject(colArray[i]));
            }
            list.add(rowList);
        }
        return list;
    }

    /**
     * 关闭数据库连接
     *
     * @param conn
     * @param st
     * @param rs
     */
    @Override
    public void close(Connection conn, Statement st, ResultSet rs) {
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
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }
}
