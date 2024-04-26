package org.dows.cdc.repository.impl;

import org.dows.cdc.entity.ColumnInfo;
import org.dows.cdc.entity.TableInfo;
import org.dows.cdc.mapper.MysqlQueryDao;
import org.dows.cdc.repository.MysqlSchemaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MysqlSchemaRepositoryImpl implements MysqlSchemaRepository {

    @Autowired
    private MysqlQueryDao mysqlQueryDao;

    @Override
    public List<TableInfo> getDataBaseAndTables(String url) {
        return mysqlQueryDao.getDataBaseAndTables(url);
    }

    @Override
    public List<ColumnInfo> getTableAndColumns(String url, String tableSchema) {
        List<ColumnInfo> columnMapList = mysqlQueryDao.getTableAndColumns(url, tableSchema);
        columnMapList.forEach(column -> {

        });
        return columnMapList;
    }

}
