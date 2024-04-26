package org.dows.cdc.repository.impl;

import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.dows.cdc.entity.ColumnRule;
import org.dows.cdc.entity.DomainId;
import org.dows.cdc.entity.TableRule;
import org.dows.cdc.exception.CDCException;
import org.dows.cdc.mapper.BaseDao;
import org.dows.cdc.mapper.CopyDao;
import org.dows.cdc.repository.CopyRepository;
import org.dows.cdc.repository.DeletedRepository;
import org.dows.cdc.utils.CopyUtils;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.dows.cdc.api.contant.ComContantParam.*;
import static org.dows.cdc.repository.impl.CopyRepositoryImpl.isParent;


/**
 * @author lait  @creat 2023/11/9 19:05
 * @title DeletedRepositoryImpl
 * @description:
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class DeletedRepositoryImpl implements DeletedRepository {
    @Resource
    CopyRepository copyRepository;
    @Resource
    private CopyDao copyDao;
    @Resource
    private BaseDao baseDao;

    @Override
    public Map<String, List<DomainId>> deletedByDomainId(String host, DomainId domain, TableRule tableRule) {
        this.checkParams(tableRule, domain);
        String dataBaseTable = tableRule.getSource();
        StringBuffer columnArray = new StringBuffer(PRIMARY_KEY);

        //关系列-值
        Map<String, StringBuffer> oldValueMap = new HashMap<>();
        tableRule.getColumns().forEach(columnRule -> {
            if (!PRIMARY_KEY.equals(columnRule.getName())) {
                if (columnRule.getPid() || columnRule.getChild()) {
                    columnArray.append(COMMA).append(columnRule.getName());
                }
                if (columnRule.getRelation()) {
                    if (StringUtils.isBlank(oldValueMap.get(columnRule.getName()))) {
                        oldValueMap.put(columnRule.getName(), new StringBuffer());
                    }
                    columnArray.append(COMMA).append(columnRule.getName());
                }
            }
        });
        // 表数据
        List<List<Object>> tableValues = copyDao.queryTableValues(columnArray.toString(), dataBaseTable, domain, host);
        if (CollectionUtils.isEmpty(tableValues)) {
            log.info("没有找到数据:" + dataBaseTable);
            return new HashMap<>();
        }
        // 本表所有数据集
        List<List<Object>> resultTable = new ArrayList<>();
        // 本表有级联父子
        if (isParent(tableRule)) {
            copyRepository.queryTableValuesByPid(resultTable, tableValues, columnArray.toString(), tableRule, host);
        }
        //先处理父级数据
        resultTable.addAll(0, tableValues);
        String[] columns = columnArray.toString().split(COMMA);
        StringBuffer ids = new StringBuffer();
        for (List<Object> row : resultTable) {
            for (int i = 0; i < columns.length; i++) {
                String column = columns[i];
                String oldColumnValue = row.get(i) == null ? null : row.get(i).toString();
                ColumnRule currentColumnRule = tableRule.getColumnRule(column); //当前列规则
                if (PRIMARY_KEY.equals(column)) {
                    ids.append(SINGLE_QUOTES).append(oldColumnValue).append(SINGLE_QUOTES).append(COMMA);
                }
                if (oldColumnValue != null && currentColumnRule != null) {
                    if (oldValueMap.containsKey(column)) {
                        oldValueMap.get(column).append(SINGLE_QUOTES).append(oldColumnValue).append(SINGLE_QUOTES).append(COMMA);
                    }
                }
            }
        }
        //关联表查询条件 当前列关联下一个表的列的查询
        Map<String, List<DomainId>> nextDomainIdMap = new HashMap<>();
        tableRule.getColumns().forEach(columnRule -> {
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
        baseDao.deletedById(host, dataBaseTable, ids.substring(0, ids.toString().length() - 1));
        return nextDomainIdMap;
    }

    public void checkParams(TableRule tableRule, DomainId domain) {
        if (tableRule == null) {
            throw new CDCException("拷贝规则不存在");
        }
        String dataBaseTable = tableRule.getSource();
        if (StringUtils.isBlank(tableRule.getSource()) || !dataBaseTable.contains(DROP)) {
            throw new CDCException("查询表名称不正确");
        }
        if (domain.isIllegal()) {
            throw new CDCException("查询参数非法");
        }
        String tableName = CopyUtils.getSecondName(dataBaseTable);
        if (tableName == null) {
            throw new CDCException("库表格式错误:" + dataBaseTable);
        }
    }
}
