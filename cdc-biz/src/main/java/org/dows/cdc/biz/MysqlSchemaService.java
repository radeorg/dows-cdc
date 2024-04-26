package org.dows.cdc.biz;

import java.util.Map;

public interface MysqlSchemaService {

    Map<String, Object> getDataBaseAndTables(String url);

    Map<String, Object> getTableAndColumns(String url, String tableSchema);

}
