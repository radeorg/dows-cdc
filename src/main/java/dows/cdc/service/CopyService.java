package dows.cdc.service;

import dows.cdc.model.DomainId;

public interface CopyService {

	Boolean duplicate(DomainId domain,String fromHost,String toHost);

	Boolean duplicateMany(String sql,DomainId domain,String formHost,String toHost);


}
