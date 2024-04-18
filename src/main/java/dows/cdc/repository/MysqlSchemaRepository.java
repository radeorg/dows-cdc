package dows.cdc.repository;

import java.util.List;

import dows.cdc.model.ColumnInfo;
import dows.cdc.model.TableInfo;

public interface MysqlSchemaRepository {

	List<TableInfo> getDataBaseAndTables(String url);

	List<ColumnInfo> getTableAndColumns(String url,String tableSchema);
}
