package org.dows.cdc.entity;


import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.Map;

@Data
public class DomainMap {
    /**
     * 表名
     */
    private String tableName;
    /**
     * 列名 oldId值 对应 newId值
     */
    private Map<String, Map<String, String>> hadoopMap;


    public DomainMap(String table, String column, String oldColumnValue, String newColumnValue) {
        super();
        this.tableName = table;
        this.hadoopMap = new HashMap<>();
        Map<String, String> columnMap = new HashMap<>();
        columnMap.put(oldColumnValue, newColumnValue);
        this.hadoopMap.put(column, columnMap);
    }

    public DomainMap(String tableName) {
        super();
        this.tableName = tableName;
        this.hadoopMap = new HashMap<>();
    }

    public DomainMap() {
        super();
    }


    // 表名为空，则认为缓存不存在
    public boolean isExist() {
        return StringUtils.isNotBlank(tableName);
    }

    public boolean isNotExist() {
        return !isExist();
    }

    // 是否存在列缓存
    public boolean isColumnCache() {
        return CollectionUtils.isEmpty(hadoopMap);
    }

    public boolean iSCurrentCache(String column) {
        if (isColumnCache()) {
            return false;
        }
        return CollectionUtils.isEmpty(this.hadoopMap.get(column));
    }

    public String toString() {
        return "{" + tableName + "," + hadoopMap.toString() + "}";
    }

}
