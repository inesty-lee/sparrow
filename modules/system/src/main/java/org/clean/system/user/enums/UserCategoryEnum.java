package org.clean.system.user.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import com.mybatisflex.annotation.EnumValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 平台账号类型。
 * <p>账号类型只用于登录入口、列表过滤和路由，不直接作为权限依据：
 * 管理员由角色（SUPER_ADMIN / 平台运营角色）判定，B 端权限由商家成员关系 + 部门角色判定。
 */
@Getter
@RequiredArgsConstructor
public enum UserCategoryEnum {

    /** 平台账号：平台运营、超级管理员 */
    PLATFORM("PLATFORM", "平台账号"),

    /** B 端账号：商家员工，需要通过 b_user_membership 进入商家 */
    B("B", "B端账号"),

    /** C 端账号：消费者，可跨商家使用 */
    C("C", "C端账号");

    @EnumValue
    @JsonValue
    private final String code;
    private final String desc;

    public static UserCategoryEnum fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (UserCategoryEnum value : values()) {
            if (value.code.equalsIgnoreCase(code) || value.name().equalsIgnoreCase(code)) {
                return value;
            }
        }
        return null;
    }
}
