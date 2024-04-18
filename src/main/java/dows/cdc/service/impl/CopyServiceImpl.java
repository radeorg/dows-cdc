package dows.cdc.service.impl;

import com.google.common.collect.Lists;
import dows.cdc.config.CdcConfig;
import dows.cdc.model.DomainId;
import dows.cdc.model.DomainMap;
import dows.cdc.model.TableRule;
import dows.cdc.repository.CopyRepository;
import dows.cdc.service.CopyService;
import dows.cdc.utils.CopyUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

import static dows.cdc.contant.ComContantParam.COMMA;
import static dows.cdc.contant.ComContantParam.SINGLE_QUOTES;


/**
 * 拷贝服务类
 */
@Service
@Slf4j
public class CopyServiceImpl implements CopyService {

    @Autowired
    private CopyRepository copyRepository;
    @Autowired
    private CdcConfig cdcConfig;


    public Boolean duplicate(DomainId domainId) {
        long startTime = System.currentTimeMillis();
//        PersonCaseIndicator personCaseIndicator = new PersonCaseIndicator();
//        this.duplicate(personCaseIndicator.getCopyTableRuleList(), personCaseIndicator.getDoMainId(id));
        this.duplicate(cdcConfig.takeTables(), domainId);

        long entTime = System.currentTimeMillis();
        log.info("CopyServiceImpl[duplicate]耗时:" + (entTime - startTime) + "ms");
        return true;
    }

    private void duplicate(List<TableRule> tableRuleList, DomainId doMainId) {
        Map<String, DomainMap> tableCacheMap = new HashMap<>();
        for (TableRule tableRule : tableRuleList) {
            String tableName = CopyUtils.getSecondName(tableRule.getSource());
            if (tableName != null) {
                if (tableName.equals(doMainId.getTableName())) {
                    tableCacheMap.put(tableName, new DomainMap(doMainId.getTableName(), doMainId.getColumnName(), doMainId.getOldId(), doMainId.getNewId()));
                } else {
                    tableCacheMap.put(tableName, new DomainMap(tableName));
                }
            }
        }
        Map<String, List<DomainId>> allDomainIdMap = new HashMap<>();
        allDomainIdMap.put(doMainId.getTableName(), Lists.newArrayList(doMainId));
        for (TableRule tableRule : tableRuleList) {
            String tableName = CopyUtils.getSecondName(tableRule.getSource());
            if (tableName != null) {
                List<DomainId> domainIds = allDomainIdMap.get(tableName);
                if (CollectionUtils.isEmpty(domainIds)) {
                    continue;
                }
                Iterator<DomainId> iterator = domainIds.listIterator();
                while (iterator.hasNext()) {
                    DomainId nextDomainId = iterator.next();
                    if (tableName.equals(nextDomainId.getTableName())) {
                        allDomainIdMap.putAll(copyRepository.aloneDuplicate(nextDomainId, tableRule, tableCacheMap));
                        iterator.remove();
                    }
                }
            }
        }
        log.info("domain map :{}", tableCacheMap);
    }

    @Override
    public Boolean duplicate(DomainId domainId, String fromHost, String toHost) {
        long startTime = System.currentTimeMillis();
        this.duplicate(cdcConfig.takeTables(), domainId, fromHost, toHost);
        long entTime = System.currentTimeMillis();
        log.info("CopyServiceImpl[duplicate]耗时:" + (entTime - startTime) + "ms");
        return true;
    }

    private void duplicate(List<TableRule> tableRuleList, DomainId doMainId, String fromHost, String toHost) {
        Map<String, DomainMap> tableCacheMap = new HashMap<>();
        for (TableRule tableRule : tableRuleList) {
            String tableName = CopyUtils.getSecondName(tableRule.getSource());
            if (tableName != null) {
                if (tableName.equals(doMainId.getTableName())) {
                    tableCacheMap.put(tableName, new DomainMap(doMainId.getTableName(), doMainId.getColumnName(), doMainId.getOldId(), doMainId.getNewId()));
                } else {
                    tableCacheMap.put(tableName, new DomainMap(tableName));
                }
            }
        }
        Map<String, List<DomainId>> allDomainIdMap = new HashMap<>();
        allDomainIdMap.put(doMainId.getTableName(), Lists.newArrayList(doMainId));

        for (TableRule tableRule : tableRuleList) {
            copyRepository.syncCreateTableSchema(fromHost, toHost, tableRule.getSource());
            String tableName = CopyUtils.getSecondName(tableRule.getSource());
            if (tableName != null) {
                List<DomainId> domainIds = allDomainIdMap.get(tableName);
                if (CollectionUtils.isEmpty(domainIds)) {
                    continue;
                }
                Iterator<DomainId> iterator = domainIds.listIterator();
                while (iterator.hasNext()) {
                    DomainId nextDomainId = iterator.next();
                    if (tableName.equals(nextDomainId.getTableName())) {
                        allDomainIdMap.putAll(copyRepository.aloneDuplicate(nextDomainId, tableRule, tableCacheMap, fromHost, toHost));
                        iterator.remove();
                    }
                }
            }
        }
        log.info("domain map :{}", tableCacheMap);
    }

    @Override
    public Boolean duplicateMany(String sql, DomainId domain, String formHost, String toHost) {
        Set<String> oldIds = copyRepository.queryDomainId(sql, formHost);
        domain.setTableName("case_indicator_category_principal_ref");
        domain.setColumnName("principal_id");
        oldIds.forEach(oldId -> {
            domain.setOldId(oldId);
            domain.setNewId(String.valueOf(Long.valueOf(oldId) + 1));
            this.duplicate(cdcConfig.takeTables(), domain, formHost, toHost);
        });
        return true;
    }

    /**
     * @param isFull 全量开关
     */
    private void syncCreateTableSchema(String formHost, String toHost, String dataBaseTable, Boolean isFull) {
        String formColumn = copyRepository.columnListByTableName(dataBaseTable, formHost);
        String toColumn = copyRepository.columnListByTableName(dataBaseTable, toHost);
        List<String> formColumnList = Lists.newArrayList(formColumn.split(COMMA));
        List<String> leaveColumnList = Lists.newArrayList(toColumn.split(COMMA));
        StringBuffer addColumn = new StringBuffer();
        formColumnList.forEach(column -> {
            if (leaveColumnList.contains(column)) {
                leaveColumnList.remove(column);
            } else {
                addColumn.append(SINGLE_QUOTES).append(column).append(SINGLE_QUOTES).append(COMMA);
            }
        });

        if (isFull != null && isFull) {
            copyRepository.deletedColumnByColumnName(toHost, dataBaseTable, leaveColumnList);
        }
        copyRepository.createColumnByColumnInfo(formHost, toHost, dataBaseTable, addColumn.toString());
    }
}
