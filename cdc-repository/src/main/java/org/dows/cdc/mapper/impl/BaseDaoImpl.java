package org.dows.cdc.mapper.impl;

import cn.hutool.core.collection.CollectionUtil;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.dows.cdc.entity.ColumnInfo;
import org.dows.cdc.entity.JdbcTemplateContext;
import org.dows.cdc.mapper.BaseDao;
import org.dows.cdc.utils.CopyUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.dows.cdc.api.contant.ComContantParam.COMMA;
import static org.dows.cdc.api.contant.ComContantParam.SINGLE_QUOTES;


/**
 * @author lait  @creat 2023/11/9 10:03
 * @title BaseDao
 * @description:
 */
@Component
@RequiredArgsConstructor
public class BaseDaoImpl implements BaseDao {

    public final static String DEFAULT_CHARACTER_SET = "utf8_general_ci";
    public final static String CHARACTER_TABLE = "create table if not exists ";
    public final static String PRIMARY_KEY_TYPE = "PRI";
    public final static String PUNIQUE_INDEX_TYPE = "UNI";
    private final static String ALTER_TABLE = "ALTER TABLE ";
    private final static String DROP_COLUMN = " DROP COLUMN ";
    private final static String ADD_COLUMN = " ADD COLUMN ";

    @Override
    public Boolean createTableSchema(String toHost, String tableSchema) {
        JdbcTemplate jdbcTemplate = JdbcTemplateContext.getJdbcTemplate(toHost);
        //maysql 8.0之后字符集默认是 utf8mb4 所以不设置
        String sql = "CREATE DATABASE " + CopyUtils.getFirstName(tableSchema);
        jdbcTemplate.execute(sql);
        return true;
    }

    @Override
    public Boolean createTableByTableName(String toHost, String tableSchema, List<ColumnInfo> columnInfoS) {
        JdbcTemplate jdbcTemplate = JdbcTemplateContext.getJdbcTemplate(toHost);
        String sql = takeCreateTableSql(tableSchema, columnInfoS);
        jdbcTemplate.execute(sql);
        return true;
    }

    @Override
    public Boolean createColumnByColumnInfo(String toHost, String tableSchema, List<ColumnInfo> columnInfoS) {
        JdbcTemplate jdbcTemplate = JdbcTemplateContext.getJdbcTemplate(toHost);
        StringBuffer sql = new StringBuffer(ALTER_TABLE);
        sql.append(tableSchema);
        for (int i = 0; i < columnInfoS.size(); i++) {
            ColumnInfo columnInfo = columnInfoS.get(i);
            sql.append(ADD_COLUMN).append(columnInfo.getColumnName()).append(" ");
            sql.append(columnInfo.getColumnType()).append(" NULL ");
            if (i < columnInfoS.size() - 1) {
                sql.append(COMMA);
            }
        }
        System.out.println(sql);
        jdbcTemplate.execute(sql.toString());
        return true;
    }

    @Override
    public Boolean deletedColumnByColumnName(String toHost, String tableSchema, List<String> columns) {
        JdbcTemplate jdbcTemplate = JdbcTemplateContext.getJdbcTemplate(toHost);
        StringBuffer sql = new StringBuffer(ALTER_TABLE);
        sql.append(tableSchema);
        for (int i = 0; i < columns.size(); i++) {
            sql.append(DROP_COLUMN).append(columns.get(i));
            if (i < columns.size() - 1) {
                sql.append(COMMA);
            }
        }
        System.out.println(sql);
        jdbcTemplate.execute(sql.toString());
        return true;
    }

    @Override
    public List<ColumnInfo> queryColumnInfoByTableName(String formHost, String tableSchema) {
        JdbcTemplate jdbcTemplate = JdbcTemplateContext.getJdbcTemplate(formHost);
        String sql = "SELECT COLUMN_NAME,COLUMN_TYPE,COLUMN_KEY,EXTRA,COLUMN_COMMENT FROM information_schema.COLUMNS WHERE TABLE_SCHEMA ='" + CopyUtils.getFirstName(tableSchema) + "' and TABLE_NAME = '" + CopyUtils.getSecondName(tableSchema) + "' ORDER BY ORDINAL_POSITION ASC";
        SqlRowSet sqlRowSet = jdbcTemplate.queryForRowSet(sql);
        return getColNames(sqlRowSet);
    }

    @Override
    public List<ColumnInfo> queryColumnInfoByTableName(String formHost, String tableSchema, String columns) {
        JdbcTemplate jdbcTemplate = JdbcTemplateContext.getJdbcTemplate(formHost);
        String sql = "SELECT COLUMN_NAME,COLUMN_TYPE,COLUMN_KEY,EXTRA,COLUMN_COMMENT FROM information_schema.COLUMNS WHERE TABLE_SCHEMA ='" + CopyUtils.getFirstName(tableSchema) + "' and TABLE_NAME = '" + CopyUtils.getSecondName(tableSchema) + "' AND COLUMN_NAME IN(" + columns + ") ORDER BY ORDINAL_POSITION ASC";
        SqlRowSet sqlRowSet = jdbcTemplate.queryForRowSet(sql);
        return getColNames(sqlRowSet);
    }

    @Override
    public Boolean queryTableSchemaIsExist(String toHost, String tableSchema) {
        JdbcTemplate jdbcTemplate = JdbcTemplateContext.getJdbcTemplate(toHost);
        String sql = "SELECT * FROM information_schema.SCHEMATA WHERE SCHEMA_NAME ='" + CopyUtils.getFirstName(tableSchema) + "' ";
        SqlRowSet sqlRowSet = jdbcTemplate.queryForRowSet(sql);
        return sqlRowSet.next();
    }

    @Override
    public Boolean queryTableIsExist(String toHost, String tableSchema) {
        JdbcTemplate jdbcTemplate = JdbcTemplateContext.getJdbcTemplate(toHost);
        String sql = "SELECT TABLE_NAME,TABLE_COMMENT FROM information_schema.TABLES WHERE TABLE_SCHEMA ='" + CopyUtils.getFirstName(tableSchema) + "' and TABLE_NAME ='" + CopyUtils.getSecondName(tableSchema) + "'";
        SqlRowSet sqlRowSet = jdbcTemplate.queryForRowSet(sql);
        return sqlRowSet.next();
    }

    /**
     * @param ids id1,id2,id3,
     */
    @Override
    public Boolean deletedById(String host, String tableSchema, String ids) {
        JdbcTemplate jdbcTemplate = JdbcTemplateContext.getJdbcTemplate(host);
        String sql = "DELETE FROM " + tableSchema + " WHERE id IN (" + ids + ")";
        jdbcTemplate.execute(sql);
        return true;
    }

    private List<ColumnInfo> getColNames(SqlRowSet sqlRowSet) {
        if (sqlRowSet == null) {
            return null;
        }
        List<ColumnInfo> list = CollectionUtil.newArrayList();
        while (sqlRowSet.next()) {
            ColumnInfo columnInfo = new ColumnInfo();
            columnInfo.setColumnName(sqlRowSet.getString("COLUMN_NAME"));
            columnInfo.setColumnType(sqlRowSet.getString("COLUMN_TYPE"));
            columnInfo.setColumnKey(sqlRowSet.getString("COLUMN_KEY"));
            columnInfo.setAutoIncrement(sqlRowSet.getString("EXTRA"));
            columnInfo.setDescr(sqlRowSet.getString("COLUMN_COMMENT"));
            list.add(columnInfo);
        }
        return list;
    }

    /**
     * 根据列详情 组装 建表sql
     */
    private String takeCreateTableSql(String tableSchema, List<ColumnInfo> columnInfoList) {
        StringBuilder createSql = new StringBuilder(CHARACTER_TABLE);
        createSql.append(tableSchema).append(" (");
        columnInfoList.forEach(columnInfo -> {
            createSql.append(columnInfo.getColumnName()).append(" ")
                    .append(columnInfo.getColumnType()).append(" ");
            if (PRIMARY_KEY_TYPE.equals(columnInfo.getColumnKey())) {//主键类型
                createSql.append("NOT NULL AUTO_INCREMENT ");
            } else {
                createSql.append("NULL DEFAULT NULL ");
            }
            if (StringUtils.isNotBlank(columnInfo.getDescr())) {
                createSql.append("COMMENT ").append(SINGLE_QUOTES).append(columnInfo.getDescr()).append(SINGLE_QUOTES);
            }
            if (PRIMARY_KEY_TYPE.equals(columnInfo.getColumnKey())) {//主键类型
                createSql.append("primary key ");
            }
            createSql.append(COMMA);
        });

        AtomicBoolean fg = new AtomicBoolean(true);
        columnInfoList.forEach(columnInfo -> {
            if (PUNIQUE_INDEX_TYPE.equals(columnInfo.getColumnKey())) {//索引类型
                fg.set(false);
                createSql.append(" constraint unique_").append(columnInfo.getColumnName())
                        .append(" unique (").append(columnInfo.getColumnName()).append(")");
            }
        });
        if (fg.get()) {
            String sql = createSql.substring(0, createSql.toString().length() - 1);
            return sql + ")";
        } else {
            return createSql.append(")").toString();
        }
//        return COMMA.equals(createSql1.substring(createSql1.toString().length()-1)) ? createSql1.substring(0, createSql1.toString().length() - 1) : createSql1.toString();
    }
}
