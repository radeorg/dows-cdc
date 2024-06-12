package org.dows.cdc.mapper;

import org.dows.cdc.api.ViewField;

import java.util.List;

public interface ViewDao {

    boolean createView(String sql,String host);

    boolean dropView(String viewName,String name);

    List<String> listView(String moduleName);

    List<ViewField> getViewInfo(String moduleName, String viewName);
}
