package dows.cdc.dao;

import dows.cdc.model.ColumnInfo;
import dows.cdc.model.TableInfo;

import java.util.List;
import java.util.Map;

public interface MysqlQueryDao {

	List<TableInfo> getDataBaseAndTables(String url);

	List<ColumnInfo> getTableAndColumns(String url, String tableSchema);


}
