package org.dows.cdc.repository;


import org.dows.cdc.entity.ColumnInfo;
import org.dows.cdc.entity.TableInfo;

import java.util.List;

public interface MysqlSchemaRepository {

    List<TableInfo> getDataBaseAndTables(String url);

    List<ColumnInfo> getTableAndColumns(String url, String tableSchema);
}
