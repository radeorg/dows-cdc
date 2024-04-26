package org.dows.cdc.biz;


import org.dows.cdc.entity.DomainId;

/**
 * @author lait  @creat 2023/11/9 17:48
 * @title DeletedByDomainIdService
 * @description:
 */
public interface DeletedService {

    Boolean deletedByDomainId(DomainId domain, String host);

}
