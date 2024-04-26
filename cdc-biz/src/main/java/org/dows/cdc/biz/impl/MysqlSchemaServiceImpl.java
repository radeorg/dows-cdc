package org.dows.cdc.biz.impl;

import org.dows.cdc.biz.MysqlSchemaService;
import org.dows.cdc.entity.ColumnInfo;
import org.dows.cdc.entity.TableInfo;
import org.dows.cdc.repository.MysqlSchemaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MysqlSchemaServiceImpl implements MysqlSchemaService {

    @Autowired
    private MysqlSchemaRepository mysqlSchemaRepository;

    @Override
    public Map<String, Object> getDataBaseAndTables(String url) {
        // TODO Auto-generated method stub
        List<TableInfo> tableList = mysqlSchemaRepository.getDataBaseAndTables(url);

        Map<String, List<TableInfo>> tableMap = tableList.stream()
                .collect(Collectors.groupingBy(TableInfo::getDatabase));
        return new HashMap<>(tableMap);
    }

    @Override
    public Map<String, Object> getTableAndColumns(String url, String tableSchema) {
        List<ColumnInfo> columnList = mysqlSchemaRepository.getTableAndColumns(url, tableSchema);
        Map<String, List<ColumnInfo>> columnMap = columnList.stream()
                .collect(Collectors.groupingBy(ColumnInfo::getTableName));
        return new HashMap<>(columnMap);
    }

}
