package org.dows.cdc.repository;


import org.dows.cdc.entity.DomainId;
import org.dows.cdc.entity.DomainMap;
import org.dows.cdc.entity.TableRule;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface CopyRepository {

    Map<String, List<DomainId>> aloneDuplicate(DomainId domainId, TableRule tableRule, Map<String, DomainMap> tableCacheMap);

    Map<String, List<DomainId>> aloneDuplicate(DomainId domainId, TableRule tableRule, Map<String, DomainMap> tableCacheMap, String formHost, String toHost);


    /**
     * 根据查询sql 返回数据
     */
    Set<String> queryDomainId(String sql, String formHost);

    /**
     * 同步句表结构
     *
     * @param formHost    源地址
     * @param toHost      目标地址
     * @param tableSchema 库表
     */
    void syncCreateTableSchema(String formHost, String toHost, String tableSchema);

    /**
     * 查询当前表所有列
     */
    String columnListByTableName(String dataBaseTableName, String host);

    /**
     * 根据父列查询 子列集
     *
     * @param resultTable   结果值集合
     * @param tableValues   父列行值集合
     * @param column        父列名称
     * @param copyTableRule 表规则
     * @param formHost      源地址
     */
    void queryTableValuesByPid(List<List<Object>> resultTable, List<List<Object>> tableValues,
                               String column, TableRule copyTableRule, String formHost);

    /**
     * 根据列名集删除表列
     */
    Boolean deletedColumnByColumnName(String toHost, String tableSchema, List<String> columns);

    /**
     * 根据表和列新增列
     */
    Boolean createColumnByColumnInfo(String formHost, String toHost, String tableSchema, String columns);
}
