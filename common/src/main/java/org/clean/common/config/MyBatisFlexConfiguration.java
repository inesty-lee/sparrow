package org.clean.common.config;

import com.mybatisflex.annotation.InsertListener;
import com.mybatisflex.annotation.UpdateListener;
import com.mybatisflex.core.FlexGlobalConfig;
import com.mybatisflex.core.dialect.DbType;
import com.mybatisflex.core.dialect.DialectFactory;
import com.mybatisflex.core.tenant.TenantManager;
import com.mybatisflex.spring.boot.MyBatisFlexCustomizer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.core.BaseEntity;
import org.clean.common.core.BaseEntityWithoutTenant;
import org.clean.common.core.DataPermissionEntity;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

/**
 * MyBatis-Flex 配置
 * 1. 实现审计字段（创建人、创建时间、更新人、更新时间）的自动填充
 * 2. 配置多租户数据隔离
 */
@Configuration
@Slf4j
@RequiredArgsConstructor
public class MyBatisFlexConfiguration implements MyBatisFlexCustomizer {

    private final TenantIdFactory tenantIdFactory;

    @Override
    public void customize(FlexGlobalConfig flexGlobalConfig) {
        // 注册审计字段监听器
        BaseEntityListener listener = new BaseEntityListener();
        FlexGlobalConfig.getDefaultConfig().registerInsertListener(listener, BaseEntity.class);
        FlexGlobalConfig.getDefaultConfig().registerUpdateListener(listener, BaseEntity.class);
        log.info("MyBatis-Flex 审计字段自动填充监听器注册成功");

        // 注册审计字段监听器
        BaseEntityWithoutTenantListener baseEntityWithoutTenantListener = new BaseEntityWithoutTenantListener();
        FlexGlobalConfig.getDefaultConfig().registerInsertListener(baseEntityWithoutTenantListener, BaseEntityWithoutTenant.class);
        FlexGlobalConfig.getDefaultConfig().registerUpdateListener(baseEntityWithoutTenantListener, BaseEntityWithoutTenant.class);
        log.info("MyBatis-Flex 审计字段自动填充监听器注册成功");

        // 注册数据权限监听器
        DataPermissionListener dataPermissionListener = new DataPermissionListener();
        FlexGlobalConfig.getDefaultConfig().registerInsertListener(dataPermissionListener, DataPermissionEntity.class);
        log.info("MyBatis-Flex 数据权限监听器注册成功");

        // 配置多租户
        TenantManager.setTenantFactory(tenantIdFactory);
        log.info("MyBatis-Flex 多租户配置成功");
        
        // 注册数据权限方言
        DialectFactory.registerDialect(DbType.MYSQL, new DataPermissionDialect());
        log.info("MyBatis-Flex 数据权限方言注册成功");
    }

    /**
     * 审计字段监听器实现
     */
    public static class BaseEntityListener implements InsertListener, UpdateListener {

        @Override
        public void onInsert(Object entity) {
            if (entity instanceof BaseEntity<?> baseEntity) {
                LocalDateTime now = LocalDateTime.now();
                
                // 填充时间
                if (baseEntity.getCreateTime() == null) {
                    baseEntity.setCreateTime(now);
                }
                if (baseEntity.getUpdateTime() == null) {
                    baseEntity.setUpdateTime(now);
                }

                // 设置版本号默认值
                if (baseEntity.getVersion() == null) {
                    baseEntity.setVersion(0L);
                }

                // 填充人员
                SessionUser user = AuthContextHolder.getUser();
                if (user != null) {
                    if (baseEntity.getCreateBy() == null) {
                        baseEntity.setCreateBy(user.getUserId());
                    }
                    if (baseEntity.getUpdateBy() == null) {
                        baseEntity.setUpdateBy(user.getUserId());
                    }
                }
            }
        }

        @Override
        public void onUpdate(Object entity) {
            if (entity instanceof BaseEntity<?> baseEntity) {
                // 填充更新时间
                baseEntity.setUpdateTime(LocalDateTime.now());
                // 填充更新人
                SessionUser user = AuthContextHolder.getUser();
                if (user != null) {
                    baseEntity.setUpdateBy(user.getUserId());
                }
            }
        }
    }

    public static class BaseEntityWithoutTenantListener implements InsertListener, UpdateListener {

        @Override
        public void onInsert(Object entity) {
            if (entity instanceof BaseEntityWithoutTenant<?> baseEntity) {
                LocalDateTime now = LocalDateTime.now();

                // 填充时间
                if (baseEntity.getCreateTime() == null) {
                    baseEntity.setCreateTime(now);
                }
                if (baseEntity.getUpdateTime() == null) {
                    baseEntity.setUpdateTime(now);
                }

                // 设置版本号默认值
                if (baseEntity.getVersion() == null) {
                    baseEntity.setVersion(0L);
                }

                // 填充人员
                SessionUser user = AuthContextHolder.getUser();
                if (user != null) {
                    if (baseEntity.getCreateBy() == null) {
                        baseEntity.setCreateBy(user.getUserId());
                    }
                    if (baseEntity.getUpdateBy() == null) {
                        baseEntity.setUpdateBy(user.getUserId());
                    }
                }
            }
        }

        @Override
        public void onUpdate(Object entity) {
            if (entity instanceof BaseEntityWithoutTenant<?> baseEntity) {
                // 填充更新时间
                baseEntity.setUpdateTime(LocalDateTime.now());
                // 填充更新人
                SessionUser user = AuthContextHolder.getUser();
                if (user != null) {
                    baseEntity.setUpdateBy(user.getUserId());
                }
            }
        }
    }

    /**
     * 数据权限监听器实现
     * 自动填充DataPermissionEntity的部门ID和区域ID
     */
    public static class DataPermissionListener implements InsertListener {

        @Override
        public void onInsert(Object entity) {
            if (entity instanceof DataPermissionEntity<?> dataEntity) {
                // 获取当前登录用户信息
                SessionUser user = AuthContextHolder.getUser();
                if (user != null) {
                    // 自动填充部门ID
                    if (dataEntity.getDeptId() == null) {
                        dataEntity.setDeptId(user.getDeptId());
                    }
                }
            }
        }
    }
}
