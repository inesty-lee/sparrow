package org.clean.common.enums;

/**
 * 基础枚举接口, 所有枚举类需要实现此接口.强制定义code和desc，避免系统出现类似 state value status code 多种命名造成混乱
 */
public interface BaseEnum {
    Integer getCode();
    String getDesc();
}
