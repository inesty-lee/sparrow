package org.clean.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 防重复提交注解
 * 同一调用方在 interval 秒内提交相同内容（URI + 参数）的请求会被拒绝，
 * 参数不同不受影响。基于 Redis SETNX 实现。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RepeatSubmit {

    /**
     * 防重间隔（秒）
     */
    int interval() default 3;

    /**
     * 重复提交提示语
     */
    String message() default "请勿重复提交";
}
