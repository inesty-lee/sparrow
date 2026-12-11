package org.clean.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口限流注解（基于 Redis 固定窗口计数）
 * 用于登录防爆破、公开接口防刷等场景
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {

    /**
     * 限流资源名，默认取 方法全名
     */
    String name() default "";

    /**
     * 时间窗口内允许的最大请求次数
     */
    int limit() default 5;

    /**
     * 时间窗口长度（秒）
     */
    int period() default 60;

    /**
     * 限流维度
     */
    LimitType type() default LimitType.IP;

    /**
     * 超限提示语
     */
    String message() default "请求过于频繁，请稍后再试";

    enum LimitType {
        /** 按客户端 IP 限流（默认，适用于匿名接口如登录） */
        IP,
        /** 按登录用户限流（未登录时退化为 IP） */
        USER,
        /** 全局限流（不区分调用方） */
        GLOBAL
    }
}
