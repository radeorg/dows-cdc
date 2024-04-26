package org.dows.cdc.utils;

import io.micrometer.common.util.StringUtils;
import org.dows.cdc.entity.DomainMap;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.Map;

import static org.dows.cdc.api.contant.ComContantParam.*;


public class CopyUtils {


    public static String getFirstName(String dataBaseTableName) {
        if (StringUtils.isEmpty(dataBaseTableName) && dataBaseTableName.contains(DROP)) {
            System.out.println("库表名称不存在");
            return null;
        }
        return dataBaseTableName.split(SPLIT_DROP)[0];
    }

    public static String getSecondName(String dataBaseTableName) {
        if (StringUtils.isEmpty(dataBaseTableName) && dataBaseTableName.contains(".")) {
            System.out.println("库表名称不存在");
            return null;
        }
        return dataBaseTableName.split(SPLIT_DROP)[1];
    }

    public static String convertColumnValue(Collection<String> oldValues) {
        StringBuilder columnValue = new StringBuilder();
        oldValues.forEach(oldId -> columnValue.append(SINGLE_QUOTES).append(oldId).append(SINGLE_QUOTES).append(COMMA));
        return columnValue.substring(0, columnValue.toString().lastIndexOf(COMMA));
    }

    /**
     * 根据分布式列id 反向获取表名
     */
    public static String takeTableNameWithColumn(String column) {
        if (StringUtils.isEmpty(column) && column.contains(ID_INSEX)) {
            System.out.println("列名称为空 或者 不包含" + ID_INSEX);
            return null;
        }
        return column.substring(0, column.lastIndexOf(GLIDE_LINE));
    }

    // 从缓存中查找替换成新的id
    public static String getCacheValueByIds(String column, String columnValue,
                                            DomainMap domainMap) {
        if (StringUtils.isBlank(columnValue) && columnValue.contains(COMMA)) {
            System.out.println("列值为空 或者 不包含" + COMMA);
            return columnValue;
        }
        String[] columnValues = columnValue.split(COMMA);
        if (columnValues.length == 0) {
            System.out.println("列值只包含" + COMMA);
            return columnValue;
        }
        StringBuilder result = new StringBuilder();
        for (String value : columnValues) {
            String newId = oldIdToNewIdByCache(column, value, domainMap.getHadoopMap());
            result.append(newId).append(COMMA);
        }
        return result.substring(0, result.toString().lastIndexOf(COMMA));
    }

    public static String oldIdToNewIdByCache(String table, String column, String oldId,
                                             Map<String, DomainMap> tableCache) {
        if (StringUtils.isBlank(table) || CollectionUtils.isEmpty(tableCache)) {
            return oldId;
        }
        return oldIdToNewIdByCache(column, oldId, tableCache.get(table));
    }

    /**
     * 根据 列-列值 获取缓存中的 newId
     */
    public static String oldIdToNewIdByCache(String column, String columnValue, DomainMap domainMap) {

        if (domainMap == null || domainMap.isNotExist()
                || StringUtils.isBlank(column)) {
            return null;
        }

        return oldIdToNewIdByCache(column, columnValue, domainMap.getHadoopMap());
    }

    /**
     * 根据 列-oldId 获取 newId
     */
    public static String oldIdToNewIdByCache(String column, String oldId,
                                             Map<String, Map<String, String>> cacheHadoopMap) {
        // 列 不能为空
        if (StringUtils.isBlank(column) || CollectionUtils.isEmpty(cacheHadoopMap)) {
            return null;
        }
        return oldIdToNewIdByCache(oldId, cacheHadoopMap.get(column));
    }

    /**
     * 根据 old 获取 newId
     */
    public static String oldIdToNewIdByCache(String oldId, Map<String, String> cacheMap) {
        if (StringUtils.isBlank(oldId) || CollectionUtils.isEmpty(cacheMap)) {
            return null;
        }
        return cacheMap.get(oldId);
    }

}
