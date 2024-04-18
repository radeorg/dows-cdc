package dows.cdc.service;

import dows.cdc.model.DomainId;

/**
 * @author lait  @creat 2023/11/9 17:48
 * @title DeletedByDomainIdService
 * @description:
 */
public interface DeletedService {

    Boolean deletedByDomainId(DomainId domain, String host);

}
