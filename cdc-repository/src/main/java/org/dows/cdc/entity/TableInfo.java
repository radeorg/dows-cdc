package org.dows.cdc.entity;

import lombok.Data;

/**
 * 库表描述
 */
@Data
public class TableInfo {

    /**
     * 所属数据库
     */
    private String database;
    /**
     * 表名称
     */
    private String tableName;

    /**
     * 表说明
     */
    private String tableComment;
}
