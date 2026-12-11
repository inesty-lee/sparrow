package org.clean.common.annotation;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import org.clean.common.desensitize.DesensitizeSerializer;
import org.clean.common.enums.DesensitizeType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 字段脱敏注解（作用于 VO 的 String 字段，序列化时自动脱敏）。
 *
 * <p>用法：{@code @Desensitize(type = DesensitizeType.PHONE) private String phone;}
 *
 * <p>可见明文的条件：当前登录用户拥有 {@link #unmaskPermission()} 指定的权限
 * （超级管理员的通配符 * 自动满足）。非请求上下文（异步线程、缓存序列化等）
 * 一律按脱敏输出，避免明文意外泄漏。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@JacksonAnnotationsInside
@JsonSerialize(using = DesensitizeSerializer.class)
public @interface Desensitize {

    /** 脱敏类型 */
    DesensitizeType type();

    /** 可见明文的权限标识（拥有该权限或 * 的用户不脱敏） */
    String unmaskPermission() default "system:data:unmask";
}
