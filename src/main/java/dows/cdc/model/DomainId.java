package dows.cdc.model;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

@Data
public class DomainId {
    /**
     * 表
     */
    private String tableName;
    /**
     * 列
     */
    private String columnName;
    /**
     * 根-列值
     */
    private String oldId;
    /**
     * 新-列值
     */
    private String newId;

    public DomainId(String tableName, String columnName) {
        this.tableName = tableName;
        this.columnName = columnName;
    }

    public DomainId(){}
    public boolean isIllegal() {
        return StringUtils.isAnyBlank(tableName, columnName, oldId);
    }
    public String toString(){
        return "tableName:"+tableName+",columnName:"+columnName+",oldId:"+oldId;
    }
}
