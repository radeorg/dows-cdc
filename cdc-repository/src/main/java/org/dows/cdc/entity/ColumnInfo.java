package org.dows.cdc.entity;

import lombok.Data;

/**
 * 列描述
 */
@Data
public class ColumnInfo {
    /**
     * 所属表
     */
    private String tableName;

    /**
     * 字段名
     */
    private String columnName;
    /**
     * 字段类型
     */
    private String columnType;

    /**
     * 索引类型
     */
    private String columnKey;

    /**
     * 自增
     */
    private String autoIncrement;
    /**
     * 字段标签
     */
    private String descr;

}
