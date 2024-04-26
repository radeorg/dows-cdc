package org.dows.cdc.biz;


import org.dows.cdc.entity.DomainId;

public interface CopyService {

    Boolean duplicate(DomainId domain, String fromHost, String toHost);

    Boolean duplicateMany(String sql, DomainId domain, String formHost, String toHost);


}
