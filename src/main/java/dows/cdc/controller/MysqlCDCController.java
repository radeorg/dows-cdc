package dows.cdc.controller;

import dows.cdc.model.DomainId;
import dows.cdc.service.CopyService;
import dows.cdc.service.DeletedService;
import org.apache.commons.lang3.StringUtils;
import org.dows.framework.api.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author lait  @creat 2023/11/7 11:53
 * @title MysqlCDCController
 * @description:
 */
@RestController
public class MysqlCDCController {
    @Autowired
    private CopyService copyService;
    @Autowired
    private DeletedService deletedService;
    @RequestMapping(value = "/duplicate")
    public Response<Boolean> duplicate(DomainId domain,String formHost,String toHost) {
        String id = domain.getOldId();
        if (StringUtils.isBlank(domain.getNewId())){
            domain.setNewId(String.valueOf(Long.parseLong(id) + 1));
        }
        if (!copyService.duplicate(domain,formHost,toHost)) {
            return Response.fail();
        }
        return Response.ok();
    }

    @RequestMapping(value = "/duplicateMany")
    public Response<Boolean> duplicateMany(String sql,DomainId domain,String formHost,String toHost) {
        if (!copyService.duplicateMany(sql,domain,formHost,toHost)) {
            return Response.fail();
        }
        return Response.ok();
    }

    @RequestMapping(value = "/deletedByDomainId")
    public Response<Boolean> deletedByDomainId(DomainId domain,String host) {
        if (!deletedService.deletedByDomainId(domain,host)) {
            return Response.fail();
        }
        return Response.ok();
    }
}
