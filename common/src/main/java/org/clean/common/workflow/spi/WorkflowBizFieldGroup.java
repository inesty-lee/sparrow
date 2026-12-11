package org.clean.common.workflow.spi;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 某业务类型可配置的字段目录（按分组组织）。
 */
@Data
public class WorkflowBizFieldGroup {

    /** 分组中文名（如：基本信息、客户信息） */
    private String name;

    /** 该分组下字段列表 */
    private List<WorkflowBizField> fields = new ArrayList<>();

    public static WorkflowBizFieldGroup of(String name) {
        WorkflowBizFieldGroup group = new WorkflowBizFieldGroup();
        group.setName(name);
        return group;
    }
}
