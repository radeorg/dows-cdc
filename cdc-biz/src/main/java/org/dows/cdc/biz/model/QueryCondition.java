package org.dows.cdc.biz.model;

import java.util.Set;

/**
 * @author lait  @creat 2023/11/7 16:28
 * @title QuaryTableContion
 * @description:
 */
public class QueryCondition {
    private String column;
    private Set<String> values;

    public String getColumn() {
        return column;
    }

    public void setColumn(String column) {
        this.column = column;
    }

    public void setValues(Set<String> values) {
        this.values = values;
    }

}
