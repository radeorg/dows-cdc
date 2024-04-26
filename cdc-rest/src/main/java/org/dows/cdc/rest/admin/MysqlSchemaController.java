package org.dows.cdc.rest.admin;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.dows.cdc.biz.MysqlSchemaService;
import org.dows.framework.api.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "数据库字段管理", description = "数据库字段管理")
@RestController
public class MysqlSchemaController {

    @Autowired
    private MysqlSchemaService mysqlSchemaService;

    @Operation(summary = "获取数据库和表")
    @GetMapping(value = "/getDataBaseAndTables")
    public Response<Map<String, Object>> getDataBaseAndTables(String url) {
        Map<String, Object> map = mysqlSchemaService.getDataBaseAndTables(url);
        if (CollectionUtils.isEmpty(map)) {
            return Response.fail();
        }
        return Response.ok(map);
    }

    @Operation(summary = "获取表和字段")
    @GetMapping(value = "/getTableAndColumns")
    public Response<Map<String, Object>> getTableAndColumns(String url, String tableSchema) {
        Map<String, Object> map = mysqlSchemaService.getTableAndColumns(url, tableSchema);
        if (CollectionUtils.isEmpty(map)) {
            return Response.fail();
        }
        return Response.ok(map);
    }
}
