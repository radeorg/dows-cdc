package dows.cdc.service.impl;

import com.google.common.collect.Lists;
import dows.cdc.config.CdcConfig;
import dows.cdc.model.DomainId;
import dows.cdc.model.TableRule;
import dows.cdc.repository.DeletedRepository;
import dows.cdc.service.DeletedService;
import dows.cdc.utils.CopyUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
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
@Slf4j
@Service
public class DeletedServiceImpl implements DeletedService {
    @Autowired
    private CdcConfig cdcConfig;
    @Autowired
    private DeletedRepository deletedRepository;
    @Override
    public Boolean deletedByDomainId(DomainId domain, String host) {
        this.deletedImpl(cdcConfig.takeTables(), domain,host);
        return Boolean.TRUE;
    }

    private void deletedImpl(List<TableRule> tableRuleList,DomainId domain, String host){
        Map<String, List<DomainId>> allDomainIdMap = new HashMap<>();
        allDomainIdMap.put(domain.getTableName(), Lists.newArrayList(domain));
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
                        allDomainIdMap.putAll(deletedRepository.deletedByDomainId(host,nextDomainId, tableRule));
                        iterator.remove();
                    }
                }
            }
        }
    }
}
