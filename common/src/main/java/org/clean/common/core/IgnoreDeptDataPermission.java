package org.clean.common.core;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 部门数据权限豁免标记。
 * <p>
 * 标注在实体类上，表示该实体虽然继承了 {@link DataPermissionEntity}（含 dept_id），
 * 但对应表暂不参与部门数据权限过滤（例如 MVP 阶段尚未按部门隔离的业务表）。
 * <p>
 * 不继承 DataPermissionEntity 的实体天然不参与部门过滤，无需使用本注解；
 * 等业务放开部门隔离后，移除本注解即可恢复过滤，无需改动方言代码。
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface IgnoreDeptDataPermission {
}
