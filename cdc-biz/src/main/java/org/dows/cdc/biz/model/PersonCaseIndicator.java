package org.dows.cdc.biz.model;


import org.dows.cdc.entity.ColumnRule;
import org.dows.cdc.entity.DomainId;
import org.dows.cdc.entity.TableRule;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * hep人物案例指标复制模型
 */
public class PersonCaseIndicator {

    public DomainId getDoMainId(String id) {
//		id = "380898399031005184"
        DomainId domain = new DomainId();
        domain.setTableName("case_indicator_category_principal_ref");
        domain.setColumnName("principal_id");
        domain.setOldId(id);
        domain.setNewId(String.valueOf(Long.valueOf(id) + 1));
        return domain;
    }

    public DomainId getDoMainId1(String id) {
//		id = "380898399031005184"
        DomainId domain = new DomainId();
        domain.setTableName("case_indicator_instance");
        domain.setColumnName("principal_id");
        domain.setOldId(id);
        domain.setNewId(String.valueOf(Long.valueOf(id) + 1));
        return domain;
    }

    public List<TableRule> getCopyTableRuleList() {
        List<TableRule> list = new ArrayList<>();
        list.add(caseIndicatorCategoryPersonRef());
        list.add(caseIndicatorCategory());
        list.add(caseIndicatorInstance());
        list.add(caseIndicatorRule());
        list.add(caseExoressionRef());
        list.add(caseIndicatorExpression());
        list.add(caseIndicatorExpressionItem());
        list.add(caseIndicatorCategoryRef());
        list.add(caseIndicatorExpressionInfluence());
        list.add(caseIndicatorExpressionItem());


        return list;
    }

    // 人物案例目录关系
    private TableRule caseIndicatorCategoryPersonRef() {
        TableRule copyRule = new TableRule();
        // 本表
        copyRule.setSource("dows_hep.case_indicator_category_principal_ref");
        List<ColumnRule> list = new ArrayList<>();

        ColumnRule principal_id = new ColumnRule();
        principal_id.setName("principal_id");
        principal_id.setIsCache(true);
        list.add(principal_id);

        ColumnRule indicator_category_id = new ColumnRule();
        indicator_category_id.setName("indicator_category_id");
        indicator_category_id.setIsRelation(true);
        Map<String, String> relationMap = new HashMap<>();
        indicator_category_id.setRelationMap(relationMap);
        relationMap.put("case_indicator_category", "case_indicator_category_id");
        list.add(indicator_category_id);

//		TODO principal_id

        copyRule.setColumns(list);
        return copyRule;
    }

    // 案例指标目录
    private TableRule caseIndicatorCategory() {
        TableRule copyRule = new TableRule();
        // 本表
        copyRule.setSource("dows_hep.case_indicator_category");
        List<ColumnRule> list = new ArrayList<>();

        ColumnRule case_indicator_category_id = new ColumnRule();
        case_indicator_category_id.setName("case_indicator_category_id");
        case_indicator_category_id.setIsCache(true);
        case_indicator_category_id.setIsRelation(true);
        Map<String, String> relationMap = new HashMap<>();
        case_indicator_category_id.setRelationMap(relationMap);
        relationMap.put("case_indicator_instance", "indicator_category_id");
        list.add(case_indicator_category_id);

        copyRule.setColumns(list);
        return copyRule;
    }

    // 案例指标实例
    private TableRule caseIndicatorInstance() {
        TableRule copyRule = new TableRule();
        // 本表
        copyRule.setSource("dows_hep.case_indicator_instance");
        List<ColumnRule> list = new ArrayList<>();

        ColumnRule case_indicator_instance_id = new ColumnRule();
        case_indicator_instance_id.setName("case_indicator_instance_id");
        case_indicator_instance_id.setIsCache(true);
        case_indicator_instance_id.setIsRelation(true);
        Map<String, String> relationMap = new HashMap<>();
        relationMap.put("case_indicator_rule", "variable_id");
        relationMap.put("case_indicator_expression_ref", "reason_id");
        relationMap.put("case_indicator_category_ref", "indicator_instance_id");
        relationMap.put("case_indicator_expression_influence", "indicator_instance_id");
        case_indicator_instance_id.setRelationMap(relationMap);
        list.add(case_indicator_instance_id);

        ColumnRule indicator_category_id = new ColumnRule();
        indicator_category_id.setName("indicator_category_id");
        indicator_category_id.setIsFill(true);
        Map<String, String> fillMap = new HashMap<>();
        fillMap.put("case_indicator_category", "case_indicator_category_id");
        indicator_category_id.setFillMap(fillMap);
        list.add(indicator_category_id);

        ColumnRule principal_id = new ColumnRule();
        principal_id.setName("principal_id");
        principal_id.setIsFill(true);
        Map<String, String> fillMap1 = new HashMap<>();
        fillMap1.put("case_indicator_category_principal_ref", "principal_id");
        principal_id.setFillMap(fillMap1);
        list.add(principal_id);

//		TODO principal_id
        copyRule.setColumns(list);
        return copyRule;
    }

    // 案例指标规则
    private TableRule caseIndicatorRule() {
        TableRule copyRule = new TableRule();
        // 本表
        copyRule.setSource("dows_hep.case_indicator_rule");
        List<ColumnRule> list = new ArrayList<>();

        ColumnRule variable_id = new ColumnRule();
        variable_id.setName("variable_id");
        variable_id.setIsFill(true);
        Map<String, String> fillMap = new HashMap<String, String>();
        fillMap.put("case_indicator_instance", "case_indicator_instance_id");
        variable_id.setFillMap(fillMap);
        list.add(variable_id);

        copyRule.setColumns(list);
        return copyRule;
    }

    // 案例指标公式关系表
    private TableRule caseExoressionRef() {
        TableRule copyRule = new TableRule();
        copyRule.setSource("dows_hep.case_indicator_expression_ref");
        List<ColumnRule> list = new ArrayList<>();

        ColumnRule indicator_expression_id = new ColumnRule();
        indicator_expression_id.setName("indicator_expression_id");
        indicator_expression_id.setIsRelation(true);
        Map<String, String> relationMap = new HashMap<>();
        relationMap.put("case_indicator_expression", "case_indicator_expression_id");
        indicator_expression_id.setRelationMap(relationMap);
        list.add(indicator_expression_id);

        ColumnRule reason_id = new ColumnRule();
        reason_id.setName("reason_id");
        reason_id.setIsFill(true);
        Map<String, String> fillMap1 = new HashMap<>();
        fillMap1.put("case_indicator_instance", "case_indicator_instance_id");
        reason_id.setFillMap(fillMap1);
        list.add(reason_id);

        copyRule.setColumns(list);
        return copyRule;
    }

    // 案例指标公式
    private TableRule caseIndicatorExpression() {
        TableRule copyRule = new TableRule();
        copyRule.setSource("dows_hep.case_indicator_expression");
        List<ColumnRule> list = new ArrayList<>();

        ColumnRule case_indicator_expression_id = new ColumnRule();
        case_indicator_expression_id.setName("case_indicator_expression_id");
        case_indicator_expression_id.setIsCache(true);
        case_indicator_expression_id.setIsRelation(true);
        Map<String, String> relationMap = new HashMap<>();
        relationMap.put("case_indicator_expression_item", "indicator_expression_id");
        case_indicator_expression_id.setRelationMap(relationMap);
        list.add(case_indicator_expression_id);

        ColumnRule max_indicator_expression_item_id = new ColumnRule();
        max_indicator_expression_item_id.setName("max_indicator_expression_item_id");
        max_indicator_expression_item_id.setIsRelation(true);
        Map<String, String> relationMap1 = new HashMap<>();
        relationMap1.put("case_indicator_expression_item", "case_indicator_expression_item_id");
        max_indicator_expression_item_id.setRelationMap(relationMap1);
        list.add(max_indicator_expression_item_id);

        ColumnRule min_indicator_expression_item_id = new ColumnRule();
        min_indicator_expression_item_id.setName("min_indicator_expression_item_id");
        min_indicator_expression_item_id.setIsRelation(true);
        min_indicator_expression_item_id.setRelationMap(relationMap1);
        list.add(min_indicator_expression_item_id);

        ColumnRule case_principal_id = new ColumnRule();
        case_principal_id.setName("case_principal_id");
        case_principal_id.setIsFill(true);
        Map<String, String> fillMap = new HashMap<String, String>();
        fillMap.put("case_indicator_instance", "case_indicator_instance_id");
        case_principal_id.setFillMap(fillMap);
        list.add(case_principal_id);

        copyRule.setColumns(list);
        return copyRule;
    }

    // 案例指标公式细项
    private TableRule caseIndicatorExpressionItem() {
        TableRule copyRule = new TableRule();
        copyRule.setSource("dows_hep.case_indicator_expression_item");
        List<ColumnRule> list = new ArrayList<>();

        ColumnRule case_indicator_expression_item_id = new ColumnRule();
        case_indicator_expression_item_id.setName("case_indicator_expression_item_id");
        case_indicator_expression_item_id.setIsCache(true);
        list.add(case_indicator_expression_item_id);

        ColumnRule indicator_expression_id = new ColumnRule();
        indicator_expression_id.setName("indicator_expression_id");
        indicator_expression_id.setIsFill(true);
        Map<String, String> fillMap = new HashMap<String, String>();
        fillMap.put("case_indicator_expression", "case_indicator_expression_id");
        indicator_expression_id.setFillMap(fillMap);
        list.add(indicator_expression_id);

        ColumnRule condition_val_list = new ColumnRule();
        condition_val_list.setName("condition_val_list");
        condition_val_list.setIsFill(true);
        Map<String, String> fillMap1 = new HashMap<String, String>();
        fillMap1.put("case_indicator_instance", "case_indicator_instance_id");
        condition_val_list.setFillMap(fillMap1);
        list.add(condition_val_list);

        ColumnRule result_val_list = new ColumnRule();
        result_val_list.setName("result_val_list");
        result_val_list.setIsFill(true);
        result_val_list.setFillMap(fillMap1);
        list.add(result_val_list);

        copyRule.setColumns(list);
        return copyRule;
    }

    // 案例指标与案例指标目录
    private TableRule caseIndicatorCategoryRef() {
        TableRule copyRule = new TableRule();
        copyRule.setSource("dows_hep.case_indicator_category_ref");
        List<ColumnRule> list = new ArrayList<>();

        ColumnRule indicator_category_id = new ColumnRule();
        indicator_category_id.setName("indicator_category_id");
        indicator_category_id.setIsFill(true);
        Map<String, String> fillMap = new HashMap<String, String>();
        fillMap.put("case_indicator_category", "case_indicator_category_id");
        indicator_category_id.setFillMap(fillMap);
        list.add(indicator_category_id);

        ColumnRule indicator_instance_id = new ColumnRule();
        indicator_instance_id.setName("indicator_instance_id");
        indicator_instance_id.setIsFill(true);
        Map<String, String> fillMap1 = new HashMap<String, String>();
        fillMap1.put("case_indicator_instance", "case_indicator_instance_id");
        indicator_instance_id.setFillMap(fillMap1);
        list.add(indicator_instance_id);

        copyRule.setColumns(list);
        return copyRule;
    }

    // 案例指标影响
    private TableRule caseIndicatorExpressionInfluence() {
        TableRule copyRule = new TableRule();
        copyRule.setSource("dows_hep.case_indicator_expression_influence");
        List<ColumnRule> list = new ArrayList<>();

        ColumnRule indicator_instance_id = new ColumnRule();
        indicator_instance_id.setName("indicator_instance_id");
        indicator_instance_id.setIsFill(true);
        Map<String, String> fillMap = new HashMap<String, String>();
        fillMap.put("case_indicator_instance", "case_indicator_instance_id");
        indicator_instance_id.setFillMap(fillMap);
        list.add(indicator_instance_id);

        ColumnRule influence_indicator_instance_id_list = new ColumnRule();
        influence_indicator_instance_id_list.setName("influence_indicator_instance_id_list");
        influence_indicator_instance_id_list.setIsFill(true);
        influence_indicator_instance_id_list.setFillMap(fillMap);
        list.add(influence_indicator_instance_id_list);

        ColumnRule influenced_indicator_instance_id_list = new ColumnRule();
        influenced_indicator_instance_id_list.setName("influenced_indicator_instance_id_list");
        influenced_indicator_instance_id_list.setIsFill(true);
        influenced_indicator_instance_id_list.setFillMap(fillMap);
        list.add(influenced_indicator_instance_id_list);

        copyRule.setColumns(list);
        return copyRule;
    }
}
