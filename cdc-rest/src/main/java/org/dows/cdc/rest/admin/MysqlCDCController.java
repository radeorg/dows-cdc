package org.dows.cdc.rest.admin;

import org.apache.commons.lang3.StringUtils;
import org.dows.cdc.biz.CopyService;
import org.dows.cdc.biz.DeletedService;
import org.dows.cdc.config.CdcConfig;
import org.dows.cdc.entity.DomainId;
import org.dows.framework.api.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author lait  @creat 2023/11/7 11:53
 * @title MysqlCDCController
 * @description:
 */
@ConditionalOnBean(CdcConfig.class)
@RestController
public class MysqlCDCController {
    @Autowired

    private CopyService copyService;
    @Autowired
    private DeletedService deletedService;

    @RequestMapping(value = "/duplicate")
    public Response<Boolean> duplicate(DomainId domain, String formHost, String toHost) {
        String id = domain.getOldId();
        if (StringUtils.isBlank(domain.getNewId())) {
            domain.setNewId(String.valueOf(Long.parseLong(id) + 1));
        }
        if (!copyService.duplicate(domain, formHost, toHost)) {
            return Response.fail();
        }
        return Response.ok();
    }

    @RequestMapping(value = "/duplicateMany")
    public Response<Boolean> duplicateMany(String sql, DomainId domain, String formHost, String toHost) {
        if (!copyService.duplicateMany(sql, domain, formHost, toHost)) {
            return Response.fail();
        }
        return Response.ok();
    }

    @RequestMapping(value = "/deletedByDomainId")
    public Response<Boolean> deletedByDomainId(DomainId domain, String host) {
        if (!deletedService.deletedByDomainId(domain, host)) {
            return Response.fail();
        }
        return Response.ok();
    }
}
