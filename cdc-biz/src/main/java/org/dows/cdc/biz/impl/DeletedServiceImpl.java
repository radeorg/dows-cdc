package org.dows.cdc.biz.impl;

import cn.hutool.core.collection.CollectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.dows.cdc.biz.DeletedService;
import org.dows.cdc.config.CdcConfig;
import org.dows.cdc.entity.DomainId;
import org.dows.cdc.entity.TableRule;
import org.dows.cdc.repository.DeletedRepository;
import org.dows.cdc.utils.CopyUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * @author lait  @creat 2023/11/9 17:51
 * @title DeletedServiceImpl
 * @description: 删除复制数据
 */
@ConditionalOnBean(CdcConfig.class)
@Slf4j
@Service
public class DeletedServiceImpl implements DeletedService {
    @Autowired
    private CdcConfig cdcConfig;
    @Autowired
    private DeletedRepository deletedRepository;

    @Override
    public Boolean deletedByDomainId(DomainId domain, String host) {
        this.deletedImpl(cdcConfig.takeTables(), domain, host);
        return Boolean.TRUE;
    }

    private void deletedImpl(List<TableRule> tableRuleList, DomainId domain, String host) {
        Map<String, List<DomainId>> allDomainIdMap = new HashMap<>();
        allDomainIdMap.put(domain.getTableName(), CollectionUtil.newArrayList(domain));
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
                        allDomainIdMap.putAll(deletedRepository.deletedByDomainId(host, nextDomainId, tableRule));
                        iterator.remove();
                    }
                }
            }
        }
    }
}
