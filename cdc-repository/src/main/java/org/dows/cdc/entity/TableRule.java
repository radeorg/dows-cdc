package org.dows.cdc.entity;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.List;

import static org.dows.cdc.api.contant.ComContantParam.DROP;


@Data
public class TableRule {
    /**
     * 带库名表名
     */
    private String source;

    private List<ColumnRule> columns;

    public boolean isAvailable() {
        return StringUtils.isBlank(source) && source.contains(DROP) && !CollectionUtils.isEmpty(columns);
    }

    public ColumnRule getColumnRule(String column) {
        return columns.stream().filter(copyRule -> column.equals(copyRule.getName())).findFirst().orElse(null);
    }
}