package org.dows.cdc.rest.admin;

import io.swagger.v3.oas.annotations.Operation;
import org.dows.cdc.api.ViewField;
import org.dows.cdc.biz.impl.ViewServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ViewController {
    @Autowired
    private ViewServiceImpl viewService;

    @Operation(summary = "创建视图")
    @GetMapping(value = "/createView")
    public boolean createView(String sql, String moduleName) {
        return viewService.createView(sql, moduleName);
    }


    @Operation(summary = "删除视图")
    @GetMapping(value = "/dropView")
    public boolean dropView(String name, String moduleName) {
        return viewService.dropView(name, moduleName);
    }

    @Operation(summary = "查询视图")
    @GetMapping(value = "/listView")
    public List<String> listView(String moduleName) {
        return viewService.listView(moduleName);
    }

    @Operation(summary = "查询视图结构")
    @GetMapping(value = "/getViewInfo")
    public List<ViewField> getViewInfo(String moduleName, String viewName) {
        return viewService.getViewInfo(moduleName,viewName);
    }

}
