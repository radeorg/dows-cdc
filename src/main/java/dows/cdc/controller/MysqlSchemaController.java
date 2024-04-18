package dows.cdc.controller;

import dows.cdc.service.MysqlSchemaService;
import org.dows.framework.api.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class MysqlSchemaController {

    @Autowired
    private MysqlSchemaService mysqlSchemaService;

    @GetMapping(value = "/getDataBaseAndTables")
    public Response<Map<String, Object>> getDataBaseAndTables(String url) {
        Map<String, Object> map = mysqlSchemaService.getDataBaseAndTables(url);
        if (CollectionUtils.isEmpty(map)) {
            return Response.fail();
        }
        return Response.ok(map);
    }

    @GetMapping(value = "/getTableAndColumns")
    public Response<Map<String, Object>> getTableAndColumns(String url, String tableSchema) {
        Map<String, Object> map = mysqlSchemaService.getTableAndColumns(url, tableSchema);
        if (CollectionUtils.isEmpty(map)) {
            return Response.fail();
        }
        return Response.ok(map);
    }
}
