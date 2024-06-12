package org.dows.cdc.api;

import java.util.List;

/**
 * @description: </br>
 * @author: lait.zhang@gmail.com
 * @date: 4/26/2024 4:48 PM
 * @history: </br>
 * <author>      <time>      <version>    <desc>
 * 修改人姓名      修改时间        版本号       描述
 */
public interface CdcApi {

    boolean createView(String sql,String moduleName);

    boolean dropView(String viewName,String moduleName);

    List<String> listView(String moduleName);

    List<ViewField> getViewInfo(String moduleName, String viewName);
}
