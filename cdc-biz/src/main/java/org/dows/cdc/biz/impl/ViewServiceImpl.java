package org.dows.cdc.biz.impl;


import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.dows.cdc.api.CdcApi;
import org.dows.cdc.api.ViewField;
import org.dows.cdc.mapper.BaseDao;
import org.dows.cdc.mapper.ViewDao;
import org.dows.cdc.repository.ViewRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ViewServiceImpl implements CdcApi {

    @Resource
    private ViewRepository viewRepository;


    @Override
    public boolean createView(String sql, String moduleName) {
        return viewRepository.createView(sql, moduleName);
    }

    @Override
    public boolean dropView(String viewName, String moduleName) {
        return viewRepository.dropView(viewName, moduleName);
    }

    @Override
    public List<String> listView(String moduleName) {
        return viewRepository.listView(moduleName);
    }

    @Override
    public List<ViewField> getViewInfo(String moduleName, String viewName) {
        return viewRepository.getViewInfo(moduleName, viewName);
    }
}
