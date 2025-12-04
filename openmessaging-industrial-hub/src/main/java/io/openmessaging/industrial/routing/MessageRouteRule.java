package io.openmessaging.industrial.routing;

import io.openmessaging.message.Message;

import java.util.List;
import java.util.Map;

/**
 * 消息路由规则配置类
 */
public class MessageRouteRule {
    private String ruleId;
    private String ruleName;
    private String description;
    private String sourceType;
    private String sourceId;
    private List<String> targetIds;
    private List<RouteCondition> conditions;
    private List<RouteAction> actions;
    private Map<String, Object> metadata;

    // Getters and Setters
    public String getRuleId() {
        return ruleId;
    }

    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getSourceId() {
        return sourceId;
    }

    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
    }

    public List<String> getTargetIds() {
        return targetIds;
    }

    public void setTargetIds(List<String> targetIds) {
        this.targetIds = targetIds;
    }

    public List<RouteCondition> getConditions() {
        return conditions;
    }

    public void setConditions(List<RouteCondition> conditions) {
        this.conditions = conditions;
    }

    public List<RouteAction> getActions() {
        return actions;
    }

    public void setActions(List<RouteAction> actions) {
        this.actions = actions;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    /**
     * 路由条件类
     */
    public static class RouteCondition {
        private String conditionId;
        private String conditionType;
        private String fieldName;
        private String operator;
        private Object value;
        private Map<String, Object> metadata;

        // Getters and Setters
        public String getConditionId() {
            return conditionId;
        }

        public void setConditionId(String conditionId) {
            this.conditionId = conditionId;
        }

        public String getConditionType() {
            return conditionType;
        }

        public void setConditionType(String conditionType) {
            this.conditionType = conditionType;
        }

        public String getFieldName() {
            return fieldName;
        }

        public void setFieldName(String fieldName) {
            this.fieldName = fieldName;
        }

        public String getOperator() {
            return operator;
        }

        public void setOperator(String operator) {
            this.operator = operator;
        }

        public Object getValue() {
            return value;
        }

        public void setValue(Object value) {
            this.value = value;
        }

        public Map<String, Object> getMetadata() {
            return metadata;
        }

        public void setMetadata(Map<String, Object> metadata) {
            this.metadata = metadata;
        }
    }

    /**
     * 路由动作类
     */
    public static class RouteAction {
        private String actionId;
        private String actionType;
        private Map<String, Object> parameters;
        private Map<String, Object> metadata;

        // Getters and Setters
        public String getActionId() {
            return actionId;
        }

        public void setActionId(String actionId) {
            this.actionId = actionId;
        }

        public String getActionType() {
            return actionType;
        }

        public void setActionType(String actionType) {
            this.actionType = actionType;
        }

        public Map<String, Object> getParameters() {
            return parameters;
        }

        public void setParameters(Map<String, Object> parameters) {
            this.parameters = parameters;
        }

        public Map<String, Object> getMetadata() {
            return metadata;
        }

        public void setMetadata(Map<String, Object> metadata) {
            this.metadata = metadata;
        }
    }
}