package org.dows.cdc.repository.impl;

import cn.hutool.core.collection.CollectionUtil;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.dows.cdc.api.JdbcTemplateContext;
import org.dows.cdc.entity.*;
import org.dows.cdc.exception.CDCException;
import org.dows.cdc.mapper.BaseDao;
import org.dows.cdc.mapper.CopyDao;
import org.dows.cdc.repository.CopyRepository;
import org.dows.cdc.utils.CopyUtils;
import org.dows.sequence.api.IdGenerator;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.*;

import static org.dows.cdc.api.contant.ComContantParam.*;
import static org.dows.cdc.utils.CopyUtils.getCacheValueByIds;


@Slf4j
@Repository
@RequiredArgsConstructor
public class CopyRepositoryImpl implements CopyRepository {

    @Resource
    private CopyDao copyDao;
    @Resource
    private BaseDao baseDao;
    @Resource
    private IdGenerator idGenerator;

    public static boolean isParent(TableRule copyTableRule) {
        List<ColumnRule> columnRuleList = copyTableRule.getColumns();
        for (ColumnRule columnRule : columnRuleList) {
            if (columnRule.getPid() || columnRule.getChild()) {
                return true;
            }
        }
        return false;
    }

    private Long insertBySqlReturnNewId(String[] columns, String dataTableaName, Map<String, Object> params, String toHost) {
        if (StringUtils.isBlank(toHost)) {//取默认值
            toHost = TO_HOST;
        }
        List<String> columnList = CollectionUtil.newArrayList(columns);
        columnList.remove(PRIMARY_KEY);
        SimpleJdbcInsert simpleJdbcInsert = new SimpleJdbcInsert(JdbcTemplateContext.getJdbcTemplate(toHost));
        simpleJdbcInsert.setColumnNames(columnList);
        KeyHolder keyHolder = simpleJdbcInsert.withTableName(dataTableaName).usingGeneratedKeyColumns(PRIMARY_KEY)
                .withoutTableColumnMetaDataAccess().executeAndReturnKeyHolder((Map<String, ?>) params);

        Long id = keyHolder.getKey().longValue();
        return id;
    }

    /**
     * 查询缓存的 父id
     *
     * @return
     */
    private String getPidCacheValue(Map<String, DomainMap> tableCacheMap, TableRule copyTableRule,
                                    String columnName, String oldId) {
        if (StringUtils.isBlank(oldId)) {
            return null;
        }
        if (CollectionUtils.isEmpty(tableCacheMap)) {
            return null;
        }
        String newId = null;
        String fullName = convertPidToId(copyTableRule);
        String parentColumn = CopyUtils.getFirstName(fullName);
        String childColumn = CopyUtils.getSecondName(fullName);
        // 父级id 映射
        if (columnName.equals(parentColumn)) {
            String tableName = CopyUtils.getSecondName(copyTableRule.getSource());
            newId = CopyUtils.oldIdToNewIdByCache(childColumn, oldId,
                    tableCacheMap.get(tableName));
            if (StringUtils.isNoneBlank(newId)) {
                return newId;
            }
        }
        return newId;
    }

    /**
     * 根据 填充规则 赋值 oldId值 查询缓存
     *
     * @return newId
     */
    private String getCacheValue(Map<String, DomainMap> tableCacheMap, ColumnRule columnRule, String oldValue) {

        if (columnRule == null) {
            return null;
        }

        Map<String, String> map = columnRule.getFillMap();
        // 尚未缓存
        if (CollectionUtils.isEmpty(map)) {
            return null;
        }
        String newId = null;

        for (Map.Entry<String, String> entry : map.entrySet()) {
            String mappingTableName = entry.getKey();
            String mappingColumn = entry.getValue();
            if (oldValue.contains(COMMA)) {
                newId = getCacheValueByIds(mappingColumn, oldValue, tableCacheMap.get(mappingTableName));
            } else {
                newId = CopyUtils.oldIdToNewIdByCache(mappingColumn, oldValue, tableCacheMap.get(mappingTableName));
            }

            if (StringUtils.isNoneBlank(newId)) {
                return newId;
            }
        }
        return newId;
    }

    /**
     * 递归查询子集
     */
    @Override
    public void queryTableValuesByPid(List<List<Object>> resultTable, List<List<Object>> tableValues,
                                      String columnArray, TableRule copyTableRule, String formHost) {
        String[] columns = columnArray.split(COMMA);
        String fullName = convertPidToId(copyTableRule);
        String parentColumn = CopyUtils.getFirstName(fullName);
        String childColumn = CopyUtils.getSecondName(fullName);
        // 找父级列取值下标
        int index = 0;
        for (int i = 0; i < columns.length; i++) {
            if (childColumn.equals(columns[i])) {
                index = i;
                break;
            }
        }
        for (List<Object> columnValues : tableValues) {
            if (columnValues.get(index) != null && !"".equals(columnValues.get(index).toString().trim())) {
                String pidValue = columnValues.get(index).toString().trim();
                List<List<Object>> childTableValues = copyDao.queryTableValuesByPid(columnArray,
                        copyTableRule.getSource(), childColumn, parentColumn, pidValue, formHost);
                resultTable.addAll(childTableValues);
            }
        }
    }

    @Override
    public Boolean deletedColumnByColumnName(String toHost, String tableSchema, List<String> columns) {
        if (CollectionUtils.isEmpty(columns)) {
            return false;
        }
        return baseDao.deletedColumnByColumnName(toHost, tableSchema, columns);
    }

    @Override
    public Boolean createColumnByColumnInfo(String formHost, String toHost, String tableSchema, String columns) {
        if (StringUtils.isBlank(columns)) {
            return false;
        }
        List<ColumnInfo> columnInfos = baseDao.queryColumnInfoByTableName(formHost, tableSchema, columns.substring(0, columns.length() - 1));
        return baseDao.createColumnByColumnInfo(toHost, tableSchema, columnInfos);
    }

    /**
     * 根据列规则组装父子列
     *
     * @param copyTableRule 表规则
     * @return 结构 pidColumn.childColumn
     */
    private String convertPidToId(TableRule copyTableRule) {
        String childColumn = null;
        String parentColumn = null;
        for (ColumnRule columnRule : copyTableRule.getColumns()) {
            if (columnRule.getChild()) {
                childColumn = columnRule.getName();
            }
            if (columnRule.getPid()) {
                parentColumn = columnRule.getName();
            }
        }
        return parentColumn + DROP + childColumn;
    }

    /**
     * 强依赖规则拷贝，
     *
     * @param domainId      查询条件
     * @param tableRule     copy规则
     * @param tableCacheMap 缓存域
     * @return 返回下一轮表的查询条件
     */
    @Override
    //@DSTransactional
    public Map<String, List<DomainId>> aloneDuplicate(DomainId domainId, TableRule tableRule, Map<String, DomainMap> tableCacheMap) {
        return aloneDuplicate(domainId, tableRule, tableCacheMap, null, null);
    }

    //新生id存放缓存
    private void putCacheValue(Map<String, DomainMap> tableCacheMap, ColumnRule columnRule, String table, String oldValue, String newValue) {

        if (columnRule.getRelation()) {
            Map<String, String> relationMap = columnRule.getRelationMap();
            for (Map.Entry<String, String> entity : relationMap.entrySet()) {
                String nextTable = entity.getKey();
                String nextColumn = entity.getValue();
                if (nextColumn.contains(nextTable)) {
                    this.putCacheValue(tableCacheMap, nextTable, nextColumn, oldValue, newValue);
                }
            }
        }
    }

    private void putCacheValue(Map<String, DomainMap> tableCacheMap, String table, String column, String oldValue, String newValue) {
        if (column.contains(ID_INSEX) && column.contains(table)) { //本表分布式
            Map<String, Map<String, String>> columnCacheMap = tableCacheMap.get(table).getHadoopMap();
            if (CollectionUtils.isEmpty(columnCacheMap)) {
                columnCacheMap = new HashMap<>();
            }
            Map<String, String> cacheMap = columnCacheMap.get(column);
            if (CollectionUtils.isEmpty(cacheMap)) {
                cacheMap = new HashMap<>();
            }
            cacheMap.put(oldValue, newValue);
            columnCacheMap.put(column, cacheMap);
            tableCacheMap.get(table).setHadoopMap(columnCacheMap);
        }
    }

    @Override
    //@DSTransactional
    public Map<String, List<DomainId>> aloneDuplicate(DomainId domainId, TableRule tableRule, Map<String, DomainMap> tableCacheMap, String formHost, String toHost) {
        if (tableRule == null) {
            throw new CDCException("拷贝规则不存在");
        }
        String dataBaseTable = tableRule.getSource();
        if (StringUtils.isBlank(tableRule.getSource()) || !dataBaseTable.contains(DROP)) {
            throw new CDCException("查询表名称不正确");
        }
        if (domainId.isIllegal()) {
            throw new CDCException("查询参数非法");
        }
        String tableName = CopyUtils.getSecondName(dataBaseTable);
        if (tableName == null) {
            throw new CDCException("库表格式错误:" + dataBaseTable);
        }
        // 查询当前表列集合
        String columnArray = copyDao.columnListByTableName(dataBaseTable, formHost);
        // 表数据
        List<List<Object>> tableValues = copyDao.queryTableValues(columnArray, dataBaseTable, domainId, formHost);
        if (CollectionUtils.isEmpty(tableValues)) {
            log.info("没有找到数据:" + dataBaseTable);
            return new HashMap<>();
        }
        // 本表所有数据集
        List<List<Object>> resultTable = new ArrayList<>();
        // 本表有级联父子
        if (isParent(tableRule)) {
            queryTableValuesByPid(resultTable, tableValues, columnArray, tableRule, formHost);
        }
        //先处理父级数据
        resultTable.addAll(0, tableValues);
        String[] columns = columnArray.split(COMMA);

        // 本表缓存
        DomainMap cacheDomain = tableCacheMap.get(tableName);
        if (cacheDomain.isNotExist()) {
            cacheDomain = new DomainMap(tableName);
        }

        //关系列-值
        Map<String, StringBuilder> oldValueMap = new HashMap<>();
        tableRule.getColumns().forEach(columnRule -> {
            //是关系列
            if (columnRule.getRelation()) {
                if (StringUtils.isBlank(oldValueMap.get(columnRule.getName()))) {
                    oldValueMap.put(columnRule.getName(), new StringBuilder());
                }
            }
        });

        //行循环
        for (List<Object> row : resultTable) {
            // 获取列缓存集
            Map<String, Map<String, String>> columnCacheMap = cacheDomain.getHadoopMap();
            // 列和参数映射
            Map<String, Object> params = new HashMap<>();
            //列循环
            for (int col = 0; col < columns.length; col++) {
                String column = columns[col];
                Object oldColumnValue = row.get(col) == null ? null : row.get(col);
                ColumnRule currentColumnRule = tableRule.getColumnRule(column); //当前列规则
                String newHadoopId = null;
                Map<String, String> cacheMap = columnCacheMap.get(column); // 本列缓存
                if (TIME_COLUMN.equals(column)) {
                    params.put(TIME_COLUMN, new Date());
                    continue;
                } else if (PRIMARY_KEY.equals(column)) {
                    params.put(column, null);
                    continue;
                }
                if (oldColumnValue != null && currentColumnRule != null) {//列不为空且存在列规则
                    if (oldValueMap.containsKey(column)) {
                        oldValueMap.get(column).append(SINGLE_QUOTES).append(oldColumnValue).append(SINGLE_QUOTES).append(COMMA);
                    }
                    if (currentColumnRule.getIsPid() != null && currentColumnRule.getIsPid()) {//父列
                        if (Long.parseLong(oldColumnValue.toString()) == 0) {// 根没有父
                            newHadoopId = oldColumnValue.toString();
                        } else {
                            newHadoopId = getPidCacheValue(tableCacheMap, tableRule, column,
                                    oldColumnValue.toString());
                        }
                        params.put(column, newHadoopId);
                    } else if (column.contains(ID_INSEX) && !APP_ID.equals(column)) { //分布式id
                        if (column.equals(domainId.getColumnName())) {
                            if (cacheMap == null) {
                                newHadoopId = getCacheValue(tableCacheMap, currentColumnRule, oldColumnValue.toString());
                            } else {
                                newHadoopId = cacheMap.get(oldColumnValue.toString());
                            }

                        } else {
                            //查找缓存
                            newHadoopId = getCacheValue(tableCacheMap, currentColumnRule, oldColumnValue.toString());
                            if (StringUtils.isBlank(newHadoopId)) {//并且放缓存
                                newHadoopId = idGenerator.nextIdStr();
//                                newHadoopId = String.valueOf(RandomUtils.nextDouble()*1000000);
                                if (column.contains(tableName)) {
                                    //初次需要新建缓存
                                    if (cacheMap == null) {
                                        cacheMap = new HashMap<>();
                                        cacheMap.put(oldColumnValue.toString(), newHadoopId);
                                        columnCacheMap.put(column, cacheMap);
                                    } else {
                                        cacheMap.put(oldColumnValue.toString(), newHadoopId);
                                    }
                                } else {
                                    this.putCacheValue(tableCacheMap, currentColumnRule, tableName, oldColumnValue.toString(), newHadoopId);
                                }
                            }
                        }
                        params.put(column, newHadoopId);
                    } else {//其他列
                        params.put(column, oldColumnValue);
                    }
                } else {
                    if (column.contains(ID_INSEX) && column.contains(Objects.requireNonNull(tableName))) {//无关联本表分布式
                        params.put(column, String.valueOf(idGenerator.nextIdStr()));
                    } else {
                        params.put(column, oldColumnValue);
                    }
                }
            }
            // 新的主键
            Long newId = insertBySqlReturnNewId(columns, dataBaseTable, params, toHost);
            // 获取主键列规则
            ColumnRule columnRule = tableRule.getColumnRule(PRIMARY_KEY);
            if (columnRule != null && columnRule.getRelation()) {// 主键关系列需要缓存
                Map<String, String> cacheMap = columnCacheMap.get(PRIMARY_KEY);
                if (CollectionUtils.isEmpty(cacheMap)) {
                    cacheMap = new HashMap<>();
                }
                String oldIdValue = null;
                for (int col = 0; col < columns.length; col++) {
                    String column = columns[col];
                    // 局限性,自增主键列名必须是id
                    if (PRIMARY_KEY.equals(column)) {
                        oldIdValue = String.valueOf(row.get(col));
                        break;
                    }
                }
                // 局限性 自增主键必须是第一列
                // oldIdValue = row.get(0) == null ? null : row.get(0).toString();
                cacheMap.put(oldIdValue, String.valueOf(newId));
                columnCacheMap.put(PRIMARY_KEY, cacheMap);
            }
        }
        //关联表查询条件 当前列关联下一个表的列的查询
        Map<String, List<DomainId>> nextDomainIdMap = new HashMap<>();
        tableRule.getColumns().forEach(columnRule -> {
            //是关系列
            if (columnRule.getRelation()) {
                columnRule.getRelationMap().forEach((table, column) -> {
                    DomainId newDomainId = new DomainId();
                    newDomainId.setTableName(table);
                    newDomainId.setColumnName(column);
                    newDomainId.setOldId(oldValueMap.get(columnRule.getName()).substring(0, oldValueMap.get(columnRule.getName()).toString().length() - 1));
                    List<DomainId> domainIds = nextDomainIdMap.get(table);
                    if (CollectionUtils.isEmpty(domainIds)) {
                        domainIds = new ArrayList<>();
                    }
                    domainIds.add(newDomainId);
                    nextDomainIdMap.put(table, domainIds);
                });
            }
        });
        return nextDomainIdMap;
    }

    @Override
    public Set<String> queryDomainId(String sql, String formHost) {
        return copyDao.queryDomainId(sql, formHost);
    }

    @Override
    public void syncCreateTableSchema(String formHost, String toHost, String tableSchema) {
        Boolean isExistTableSchema = baseDao.queryTableSchemaIsExist(toHost, tableSchema);
        if (isExistTableSchema) {
            Boolean isExistTable = baseDao.queryTableIsExist(toHost, tableSchema);
            if (!isExistTable) {
                List<ColumnInfo> columnInfoList = baseDao.queryColumnInfoByTableName(formHost, tableSchema);
                baseDao.createTableByTableName(toHost, tableSchema, columnInfoList);
            } else {//增量补全字段
                syncCreateColumnSchema(formHost, toHost, tableSchema, false);
            }
        } else {
            baseDao.createTableSchema(toHost, tableSchema);
            List<ColumnInfo> columnInfoList = baseDao.queryColumnInfoByTableName(formHost, tableSchema);
            baseDao.createTableByTableName(toHost, tableSchema, columnInfoList);
        }
    }

    @Override
    public String columnListByTableName(String dataBaseTableName, String host) {
        return copyDao.columnListByTableName(dataBaseTableName, host);
    }

    private void syncCreateColumnSchema(String formHost, String toHost, String dataBaseTable, Boolean isFull) {
        String formColumn = copyDao.columnListByTableName(dataBaseTable, formHost);
        String toColumn = copyDao.columnListByTableName(dataBaseTable, toHost);
        List<String> formColumnList = CollectionUtil.newArrayList(formColumn.split(COMMA));
        List<String> leaveColumnList = CollectionUtil.newArrayList(toColumn.split(COMMA));
        StringBuffer addColumn = new StringBuffer();
        formColumnList.forEach(column -> {
            if (leaveColumnList.contains(column)) {
                leaveColumnList.remove(column);
            } else {
                addColumn.append(SINGLE_QUOTES).append(column).append(SINGLE_QUOTES).append(COMMA);
            }
        });

        if (isFull != null && isFull) {
            baseDao.deletedColumnByColumnName(toHost, dataBaseTable, leaveColumnList);
        }
        if (StringUtils.isNotBlank(addColumn)) {
            List<ColumnInfo> columnInfos = baseDao.queryColumnInfoByTableName(formHost, dataBaseTable, addColumn.toString());
            baseDao.createColumnByColumnInfo(toHost, dataBaseTable, columnInfos);
        }

    }
}
