package org.dows.cdc.mapper.impl;

import org.dows.cdc.api.JdbcTemplateContext;
import org.dows.cdc.api.ViewField;
import org.dows.cdc.mapper.ViewDao;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.lang.System.in;

@Component
public class ViewDaoImpl implements ViewDao {

    @Override
    public boolean createView(String sql,String name) {
        JdbcTemplate jdbcTemplate = JdbcTemplateContext.getJdbcTemplate(name);
        jdbcTemplate.execute(sql);
        return true;
    }

    @Override
    public boolean dropView(String viewName,String name) {
//        DROP VIEW IF EXISTS view_name;
        String sql = "DROP VIEW IF EXISTS " + viewName;
        JdbcTemplate jdbcTemplate = JdbcTemplateContext.getJdbcTemplate(name);
        jdbcTemplate.execute(sql);
        return true;
    }

    @Override
    public List<String> listView(String moduleName) {
        String sql = "SHOW FULL TABLES WHERE Table_type = 'VIEW'";
        JdbcTemplate jdbcTemplate = JdbcTemplateContext.getJdbcTemplate(moduleName);

        List<String> viewList = new ArrayList<>();
        jdbcTemplate.query(sql, (rs, rowNum) -> {
            String tableName = rs.getString(1);
            viewList.add(tableName);
            return null;
        });

        return viewList;
    }

    @Override
    public List<ViewField> getViewInfo(String moduleName, String viewName) {
        String sql = "DESCRIBE " + viewName;
        JdbcTemplate jdbcTemplate = JdbcTemplateContext.getJdbcTemplate(moduleName);
        List<ViewField> viewFieldList = new ArrayList<>();
        jdbcTemplate.query(sql, (rs, rowNum) ->{
            ViewField viewField = new ViewField();
            String fieldName = rs.getString(1);
            viewField.setFieldName(fieldName);
            String fieldType = rs.getString(2);
            viewField.setFieldType(fieldType.substring(0, fieldType.indexOf("(")));
            viewFieldList.add(viewField);
            return null;
    });
        return viewFieldList;
    }

}
