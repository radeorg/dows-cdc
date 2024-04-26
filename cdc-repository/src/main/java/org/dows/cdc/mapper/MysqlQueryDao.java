package org.dows.cdc.mapper;


import org.dows.cdc.entity.ColumnInfo;
import org.dows.cdc.entity.TableInfo;

import java.util.List;

public interface MysqlQueryDao {

    List<TableInfo> getDataBaseAndTables(String url);

    List<ColumnInfo> getTableAndColumns(String url, String tableSchema);


}
