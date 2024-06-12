package org.dows.cdc.repository.impl;

import org.dows.cdc.api.ViewField;
import org.dows.cdc.mapper.MysqlQueryDao;
import org.dows.cdc.mapper.ViewDao;
import org.dows.cdc.repository.ViewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ViewRepositoryImpl implements ViewRepository {

    @Autowired
    private ViewDao viewDao;

    @Override
    public boolean createView(String sql, String host) {
        return viewDao.createView(sql, host);
    }

    @Override
    public boolean dropView(String viewName, String name) {
        return viewDao.dropView(viewName, name);
    }

    @Override
    public List<String> listView(String moduleName) {
        return viewDao.listView(moduleName);
    }

    @Override
    public List<ViewField> getViewInfo(String moduleName, String viewName) {
        return viewDao.getViewInfo(moduleName, viewName);
    }
}
