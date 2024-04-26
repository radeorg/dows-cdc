package org.dows.cdc.entity;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

@Data
public class ColumnRule {
    /**
     * 列名
     */
    private String name;
    /**
     * 是否缓存,默认 false
     */
    private Boolean isCache;
    /**
     * 是否关系,默认 false
     */
    private Boolean isRelation;
    // 表-列
    private Map<String, String> relationMap;
    /**
     * 是否填充,默认 false
     */
    private Boolean isFill;
    // 表-列
    private Map<String, String> fillMap;
    /**
     * 父列,默认 false
     */
    private Boolean isPid;
    /**
     * 子列,默认 false
     */
    private Boolean isChild;

    // 列为空，则认为缓存不存在
    public boolean isExist() {
        return StringUtils.isNotBlank(name);
    }

    public Boolean getCache() {
        return isCache != null && isCache;
    }

    public Boolean getRelation() {
        return isRelation != null && isRelation;
    }

    public Boolean getFill() {
        return isFill != null && isFill;
    }

    public Boolean getPid() {
        return isPid != null && isPid;
    }

    public Boolean getChild() {
        return isChild != null && isChild;
    }
}
