package org.dows.cdc.repository;


import org.dows.cdc.entity.DomainId;
import org.dows.cdc.entity.TableRule;

import java.util.List;
import java.util.Map;

/**
 * @author lait  @creat 2023/11/9 18:17
 * @title DeletedRepository
 * @description:
 */
public interface DeletedRepository {
    Map<String, List<DomainId>> deletedByDomainId(String host, DomainId domain, TableRule tableRule);

}
