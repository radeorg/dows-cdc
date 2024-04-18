package dows.cdc.service.impl;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.Maps;

import dows.cdc.repository.MysqlSchemaRepository;
import dows.cdc.model.ColumnInfo;
import dows.cdc.model.TableInfo;
import dows.cdc.service.MysqlSchemaService;

@Service
public class MysqlSchemaServiceImpl implements MysqlSchemaService {

	@Autowired
	private MysqlSchemaRepository mysqlSchemaRepository;

	@Override
	public Map<String, Object> getDataBaseAndTables(String url) {
		// TODO Auto-generated method stub
		List<TableInfo> tableList = mysqlSchemaRepository.getDataBaseAndTables(url);
		Map<String, Object> resultMap = Maps.newHashMap();
		Map<String, List<TableInfo>> tableMap = tableList.stream()
				.collect(Collectors.groupingBy(TableInfo::getDatabase));
		resultMap.putAll(tableMap);
		return resultMap;
	}

	@Override
	public Map<String, Object> getTableAndColumns(String url,String tableSchema) {
		List<ColumnInfo> columnList = mysqlSchemaRepository.getTableAndColumns(url,tableSchema);
		Map<String, Object> resultMap = Maps.newHashMap();
		Map<String, List<ColumnInfo>> columnMap = columnList.stream()
				.collect(Collectors.groupingBy(ColumnInfo::getTableName));
		resultMap.putAll(columnMap);
		return resultMap;
	}

}
