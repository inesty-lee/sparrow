package org.clean.common.config;

import com.mybatisflex.core.dialect.impl.CommonsDialectImpl;
import com.mybatisflex.core.query.CPI;
import com.mybatisflex.core.query.QueryTable;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.table.TableInfo;
import com.mybatisflex.core.table.TableInfoFactory;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.core.BaseEntity;
import org.clean.common.core.BaseEntityWithoutTenant;
import org.clean.common.core.DataPermissionEntity;
import org.clean.common.core.IgnoreDeptDataPermission;
import org.clean.common.secure.DataPermissionContextHolder;
import org.clean.common.secure.DataPermissionScope;

import java.util.List;

/**
 * 数据权限方言
 * 继承 CommonsDialectImpl，重写 forSelectByQuery 方法
 * 自动为查询添加部门权限过滤条件
 * <p>
 * 过滤依据：只对「实体类继承 {@link DataPermissionEntity} 的表」做部门过滤，
 * 不再维护表名白名单——子表、系统公共表等不继承 DataPermissionEntity，天然不被过滤；
 * 个别继承了 DataPermissionEntity 但暂不需过滤的表，在实体类上标注
 * {@link IgnoreDeptDataPermission} 显式豁免。
 * <p>
 * 生效范围优先级：请求级菜单配置（{@link DataPermissionScope}，由菜单 data_scope 命中注入）
 * &gt; 登录会话按角色计算的范围。
 */
@Slf4j
public class DataPermissionDialect extends CommonsDialectImpl {

    @Override
    public String forSelectByQuery(QueryWrapper queryWrapper) {
        // 检查是否跳过数据权限（Service 显式跳过优先级最高）
        if (DataPermissionContextHolder.isSkip()) {
            return super.forSelectByQuery(queryWrapper);
        }

        // 获取所有查询表
        List<QueryTable> tables = getQueryTables(queryWrapper);
        if (tables == null || tables.isEmpty()) {
            return super.forSelectByQuery(queryWrapper);
        }
        // 生效范围：请求级（角色-菜单配置）优先，其次登录会话（角色范围）
        DataPermissionScope menuScope = DataPermissionContextHolder.getMenuScope();

        // 找到需要过滤的主表：优先取实体继承 DataPermissionEntity 的表（可按 dept_id 过滤）
        QueryTable filterTable = findFirstDataPermissionTable(tables);
        if (filterTable == null && menuScope != null && menuScope.isSelfOnly()) {
            // 请求级“仅本人”时，即使主表不是部门表（如档案类基础表，无 dept_id），
            // 仍按其 create_by 限制为本人数据
            filterTable = findFirstOwnDataTable(tables);
        }
        if (filterTable == null) {
            // 查询未涉及需要数据权限过滤的表，跳过过滤
            return super.forSelectByQuery(queryWrapper);
        }
        log.debug("数据权限过滤表: {}", tables);

        boolean allPermission = menuScope != null
                ? menuScope.isAll()
                : DataPermissionContextHolder.hasAllPermission();
        if (allPermission) {
            return super.forSelectByQuery(queryWrapper);
        }

        boolean selfOnly = menuScope != null
                ? menuScope.isSelfOnly()
                : DataPermissionContextHolder.isSelfOnly();

        // 仅本人数据权限：按 create_by 过滤
        if (selfOnly) {
            Long currentUserId = DataPermissionContextHolder.getCurrentUserId();
            if (currentUserId == null) {
                log.debug("仅本人数据权限但未获取到用户ID，查询结果将为空");
                queryWrapper.and("1 = 0");
                return super.forSelectByQuery(queryWrapper);
            }
            String createByColumn = getCreateByColumn(filterTable);
            queryWrapper.and(createByColumn + " = " + currentUserId);
            log.debug("仅本人数据权限过滤: table={}, userId={}", filterTable.getName(), currentUserId);
            return super.forSelectByQuery(queryWrapper);
        }

        // 获取数据权限部门ID列表
        List<Long> deptIds = menuScope != null ? menuScope.getDeptIds() : DataPermissionContextHolder.getDeptIds();
        if (deptIds == null || deptIds.isEmpty()) {
            log.debug("当前用户无数据权限部门，查询结果将为空");
            queryWrapper.and("1 = 0");
            return super.forSelectByQuery(queryWrapper);
        }

        // 添加部门权限过滤条件
        String deptColumn = getDeptColumn(filterTable);
        StringBuilder inClause = new StringBuilder(deptColumn).append(" IN (");
        for (int i = 0; i < deptIds.size(); i++) {
            if (i > 0) {
                inClause.append(",");
            }
            inClause.append(deptIds.get(i));
        }
        inClause.append(")");
        queryWrapper.and(inClause.toString());
        log.debug("数据权限过滤: table={}, deptIds={}", filterTable.getName(), deptIds);

        return super.forSelectByQuery(queryWrapper);
    }

    /**
     * 获取查询涉及的所有表
     */
    private List<QueryTable> getQueryTables(QueryWrapper queryWrapper) {
        try {
            return CPI.getQueryTables(queryWrapper);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 找到第一个需要过滤的表：实体类继承 DataPermissionEntity 且未标注 {@link IgnoreDeptDataPermission}
     */
    private QueryTable findFirstDataPermissionTable(List<QueryTable> tables) {
        for (QueryTable table : tables) {
            TableInfo tableInfo = resolveTableInfo(table);
            if (tableInfo == null) {
                continue;
            }
            Class<?> entityClass = tableInfo.getEntityClass();
            if (entityClass == null || !DataPermissionEntity.class.isAssignableFrom(entityClass)) {
                continue;
            }
            // 个别继承 DP 但暂不参与部门过滤的表（如 MVP 未按部门隔离），显式豁免
            if (entityClass.getAnnotation(IgnoreDeptDataPermission.class) != null) {
                continue;
            }
            return table;
        }
        return null;
    }

    /**
     * 仅本人数据权限的兜底过滤表：非部门表（无 dept_id，如档案类基础表）上，
     * 只要实体带 create_by（继承 BaseEntity / BaseEntityWithoutTenant）即可按其过滤
     */
    private QueryTable findFirstOwnDataTable(List<QueryTable> tables) {
        for (QueryTable table : tables) {
            TableInfo tableInfo = resolveTableInfo(table);
            if (tableInfo == null) {
                continue;
            }
            Class<?> entityClass = tableInfo.getEntityClass();
            if (entityClass == null) {
                continue;
            }
            if (BaseEntity.class.isAssignableFrom(entityClass)
                    || BaseEntityWithoutTenant.class.isAssignableFrom(entityClass)) {
                return table;
            }
        }
        return null;
    }

    /**
     * 通过 MyBatis-Flex 的全局表注册表反查表对应的 TableInfo。
     * 查询必然经由该表自己的 Mapper 执行，Mapper 首次使用前已注册 TableInfo，主表一定可查到；
     * 查不到（如裸 SQL 子查询等无实体映射的表）视为不需要过滤。
     */
    private TableInfo resolveTableInfo(QueryTable table) {
        if (table == null) {
            return null;
        }
        TableInfo tableInfo = TableInfoFactory.ofTableName(table.getName());
        if (tableInfo == null) {
            tableInfo = TableInfoFactory.ofTableName(table.getNameWithSchema());
        }
        return tableInfo;
    }

    /**
     * 获取部门字段名
     */
    private String getDeptColumn(QueryTable table) {
        if (table == null) {
            return "dept_id";
        }
        String alias = table.getAlias();
        if (alias != null) {
            return alias + ".dept_id";
        }
        return table.getName() + ".dept_id";
    }

    /**
     * 获取创建人字段名（用于仅本人数据过滤）
     */
    private String getCreateByColumn(QueryTable table) {
        if (table == null) {
            return "create_by";
        }
        String alias = table.getAlias();
        if (alias != null) {
            return alias + ".create_by";
        }
        return table.getName() + ".create_by";
    }
}
