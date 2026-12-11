package org.clean.common.workflow.spi;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 业务审批字段目录项。
 *
 * <p>描述某业务类型发起审批时真实存在的一个字段。业务人员配置
 * "流程模板 - 配置字段" 时看到的候选字段就来自 {@link WorkflowBizFieldProvider#catalog()}，
 * 勾选后直接据此生成 bizDisplaySchema，避免手填英文 key。
 */
@Data
@Accessors(chain = true)
public class WorkflowBizField {

    /** 字段 key，必须与业务详情对象（快照）的属性名一致 */
    private String key;

    /** 展示中文名 */
    private String label;

    /**
     * 建议控件类型：text / money / date / datetime / file / image / link / html / tag
     * 业务人员不感知，由目录给出默认值。
     */
    private String type;

    /** 所属分组中文名（如：基本信息、客户信息、合同信息），用于目录按组展示 */
    private String group;

    /** 展示列宽：1 占一列、2 占两列 */
    private Integer span;

    /** file/image 类型时对应的附件 ID 字段 key（逗号分隔），供详情渲染拼下载地址 */
    private String fileIdField;

    /** tag 类型时的标签颜色：primary/success/warning/danger/info */
    private String tagType;

    /** 业务提示语（给业务人员看的字段含义说明） */
    private String hint;

    public static WorkflowBizField of(String key, String label, String type) {
        WorkflowBizField field = new WorkflowBizField();
        field.setKey(key);
        field.setLabel(label);
        field.setType(type);
        field.setSpan(1);
        return field;
    }
}
