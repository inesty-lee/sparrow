package org.clean.system.workflow.enums;

import com.mybatisflex.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.clean.common.enums.BaseEnum;

/**
 * 审批人设置类型（对应 scWorkflow 前端 setType）
 */
@Getter
@AllArgsConstructor
public enum SetType implements BaseEnum {

    DESIGNATED_USER(1, "指定成员"),
    SUPERVISOR(2, "主管"),
    ROLE(3, "角色"),
    SELF_SELECT(4, "发起人自选"),
    SELF(5, "发起人自己"),
    MULTI_LEVEL_SUPERVISOR(7, "连续多级主管");

    @EnumValue
    private final Integer code;
    private final String desc;

    public static SetType fromCode(int code) {
        for (SetType t : values()) {
            if (t.code == code) return t;
        }
        return null;
    }
}
