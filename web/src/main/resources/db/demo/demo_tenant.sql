-- ============================================================
-- 演示数据（不属于 schema/seed 迁移，仅在 demo profile 下由 spring.sql.init 加载）
-- 加载方式：--spring.profiles.active=dev,demo
-- 脚本幂等，可重复执行；账号：demo / Demo@123456（仅用于本地演示，不要用于生产）
-- ============================================================

-- ---------- 演示商家 ----------
INSERT IGNORE INTO `sys_tenant`
(`id`, `tenant_name`, `tenant_code`, `contact_name`, `contact_phone`, `description`, `status`, `expire_time`,
 `create_time`, `update_time`, `deleted`, `version`)
VALUES (900000000000000001, '演示商家', 'DEMO', '演示账号', '13900000001', 'demo profile 自动创建的演示租户',
        1, '2099-12-31 23:59:59', NOW(), NOW(), 0, 0);

-- ---------- 演示部门 ----------
INSERT IGNORE INTO `sys_dept`
(`id`, `tenant_id`, `parent_id`, `dept_name`, `dept_code`, `sort`, `status`, `create_time`, `update_time`, `deleted`, `version`)
VALUES (900000000000000011, 900000000000000001, 0, '演示部门', 'DEMO_DEPT', 0, 1, NOW(), NOW(), 0, 0);

-- ---------- 演示角色（拥有全部菜单，便于直接体验） ----------
INSERT IGNORE INTO `sys_role`
(`id`, `tenant_id`, `role_name`, `role_code`, `role_desc`, `create_time`, `deleted`, `version`)
VALUES (900000000000000021, 900000000000000001, '演示管理员', 'DEMO_ADMIN', 'demo profile 演示角色', NOW(), 0, 0);

INSERT IGNORE INTO `sys_role_menu` (`role_id`, `menu_id`, `tenant_id`)
SELECT 900000000000000021, m.`id`, 900000000000000001 FROM `sys_menu` m;

-- ---------- 演示账号（密码：Demo@123456） ----------
INSERT IGNORE INTO `sys_user`
(`id`, `tenant_id`, `username`, `password`, `phone`, `nickname`, `real_name`, `user_category`, `state`,
 `create_time`, `update_time`, `deleted`, `version`, `login_fail_count`)
VALUES (900000000000000031, 900000000000000001, 'demo',
        '$2a$10$vS3Kw5SEQaR9jkMEaEMzhea0s/NoASIU84bqwcnkBt86G.QXSZO9.',
        '13900000001', '演示账号', '演示', 'B', '1', NOW(), NOW(), 0, 0, 0);

-- ---------- 账号关系 ----------
INSERT IGNORE INTO `sys_user_role` (`user_id`, `role_id`, `tenant_id`)
SELECT 900000000000000031, 900000000000000021, 900000000000000001
WHERE EXISTS (SELECT 1 FROM `sys_user` WHERE `id` = 900000000000000031);

INSERT IGNORE INTO `sys_user_dept` (`user_id`, `dept_id`, `is_default`)
SELECT 900000000000000031, 900000000000000011, 1
WHERE EXISTS (SELECT 1 FROM `sys_user` WHERE `id` = 900000000000000031);

INSERT IGNORE INTO `b_user_membership`
(`id`, `user_id`, `tenant_id`, `status`, `join_date`, `create_time`, `update_time`, `deleted`, `version`)
SELECT 900000000000000041, 900000000000000031, 900000000000000001, 1, CURDATE(), NOW(), NOW(), 0, 0
WHERE EXISTS (SELECT 1 FROM `sys_user` WHERE `id` = 900000000000000031);
