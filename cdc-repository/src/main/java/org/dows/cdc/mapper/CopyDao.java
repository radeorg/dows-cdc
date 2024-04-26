package org.dows.cdc.mapper;


import org.dows.cdc.entity.DomainId;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import java.util.Set;

public interface CopyDao {

    /**
     * 查询表数据
     *
     * @param columnArray       列集合 逗号分隔
     * @param dataBaseTableName 带库表名
     * @param doMainId          关键列 和 值
     * @return 表数据集合
     */
    List<List<Object>> queryTableValue(String columnArray, String dataBaseTableName, DomainId doMainId);

    /**
     * 批量查询表
     *
     * @param columnArray       列集合 逗号分隔
     * @param dataBaseTableName 带库表名
     * @param doMainId          关键列 和 值
     * @return 表数据集合
     */
    List<List<Object>> queryTableValues(String columnArray, String dataBaseTableName, DomainId doMainId, String formHost);

    /**
     * @param columnArray       列集合 逗号分隔
     * @param dataBaseTableName 带库表名
     * @param id                子级列名
     * @param pid               父级列名
     * @param pidValue          父级列值
     * @return
     */
    List<List<Object>> queryTableValuesByPid(String columnArray, String dataBaseTableName, String id, String pid,
                                             String pidValue, String formHost);

    /**
     * 查询表所有列 以逗号隔开
     *
     * @return
     */
    String columnListByTableName(String dataBaseTableName, String formHost);

    Set<String> queryDomainId(String sql, String formHost);

    void close(Connection conn, Statement st, ResultSet rs);
}
