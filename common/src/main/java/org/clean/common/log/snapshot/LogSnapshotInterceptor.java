package org.clean.common.log.snapshot;

import com.mybatisflex.core.FlexConsts;
import com.mybatisflex.core.table.IdInfo;
import com.mybatisflex.core.table.TableInfo;
import com.mybatisflex.core.table.TableInfoFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.springframework.stereotype.Component;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

/**
 * 修改前快照拦截器
 * 仅在操作日志切面开启上下文（修改类接口）时生效，按主键更新前先把整行旧数据读出来，
 * 避免为上百个修改接口逐个编写快照代码。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Intercepts({@Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})})
public class LogSnapshotInterceptor implements Interceptor {

    private final LogSnapshotStore snapshotStore;

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        if (LogSnapshotContext.isActive()) {
            capture(invocation);
        }
        return invocation.proceed();
    }

    private void capture(Invocation invocation) {
        try {
            MappedStatement ms = (MappedStatement) invocation.getArgs()[0];
            if (ms.getSqlCommandType() != SqlCommandType.UPDATE) {
                return;
            }
            // 只处理按主键更新的语句（BaseMapper.update / Model.updateById），条件批量更新无法确定单行主键，跳过
            if (!ms.getId().endsWith(".update")) {
                return;
            }
            Object entity = extractEntity(invocation.getArgs()[1]);
            if (entity == null) {
                return;
            }
            TableInfo tableInfo = TableInfoFactory.ofEntityClass(entity.getClass());
            List<IdInfo> idInfos = tableInfo.getPrimaryKeyList();
            if (idInfos == null || idInfos.size() != 1) {
                return;
            }
            IdInfo idInfo = idInfos.get(0);
            Field field = ReflectionUtils.findField(entity.getClass(), idInfo.getProperty());
            if (field == null) {
                return;
            }
            ReflectionUtils.makeAccessible(field);
            Object pkValue = field.get(entity);
            if (pkValue == null) {
                return;
            }
            Map<String, Object> before = snapshotStore.load(tableInfo.getTableName(), idInfo.getColumn(), pkValue);
            if (before != null) {
                LogSnapshotContext.addIfAbsent(new LogSnapshotContext.Snapshot(
                        tableInfo.getTableName(), idInfo.getColumn(), pkValue, before));
            }
        } catch (Exception e) {
            // 快照采集失败不能影响正常业务（自定义 update 语句等非实体参数会走到这里）
            log.debug("采集修改前快照失败: {}", e.getMessage());
        }
    }

    /**
     * MyBatis-Flex 的主键更新参数为 ParamMap，实体放在 $$entity 下
     */
    private Object extractEntity(Object parameter) {
        if (parameter instanceof Map<?, ?> paramMap) {
            return paramMap.get(FlexConsts.ENTITY);
        }
        return null;
    }
}
