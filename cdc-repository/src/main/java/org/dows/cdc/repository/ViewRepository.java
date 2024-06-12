package org.dows.cdc.repository;

import org.dows.cdc.api.ViewField;

import java.util.List;

public interface ViewRepository {

    boolean createView(String sql,String host);

    boolean dropView(String viewName,String name);

    List<String> listView(String moduleName);

    List<ViewField> getViewInfo(String moduleName, String viewName);
}
