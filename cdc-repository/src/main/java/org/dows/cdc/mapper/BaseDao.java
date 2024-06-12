package org.dows.cdc.mapper;


import org.dows.cdc.entity.ColumnInfo;

import java.util.List;

/**
 * @author lait  @creat 2023/11/9 10:04
 * @title BaseDao
 * @description:
 */
public interface BaseDao {

    /**
     * 创建库
     *
     * @param toHost      目标地址
     * @param tableSchema 库 表 名
     * @return 布尔
     */
    Boolean createTableSchema(String toHost, String tableSchema);

    /**
     * 创建表
     */
    Boolean createTableByTableName(String toHost, String tableSchema, List<ColumnInfo> columnInfoS);

    /**
     * 表新增字段
     */
    Boolean createColumnByColumnInfo(String toHost, String tableSchema, List<ColumnInfo> columnInfoS);

    /**
     * 删除表字段
     */
    Boolean deletedColumnByColumnName(String toHost, String tableSchema, List<String> columns);

    /**
     * 查询表列详情
     *
     * @param tableSchema 库 表 名
     */
    List<ColumnInfo> queryColumnInfoByTableName(String formHost, String tableSchema);

    /**
     * 查询列详情
     *
     * @param columns 查询列组合
     */
    List<ColumnInfo> queryColumnInfoByTableName(String formHost, String tableSchema, String columns);

    /**
     * 查询 库 表是否存在
     *
     * @param tableSchema 库 表 名
     */
    Boolean queryTableSchemaIsExist(String toHost, String tableSchema);

    /**
     * 查询表是否存在
     *
     * @param tableSchema 库 表 名
     */
    Boolean queryTableIsExist(String toHost, String tableSchema);

    /**
     * 根据主键删除表数据
     */
    Boolean deletedById(String host, String tableSchema, String ids);




}
