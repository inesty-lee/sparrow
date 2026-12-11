package org.clean.common.log.snapshot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 修改类操作的前后快照上下文（线程级）
 * 由日志切面开启，MyBatis 更新拦截器在真正执行 UPDATE 前把旧数据放进来，
 * 切面在请求结束后再查一次新数据，最终写入操作日志用于前后比对。
 */
public final class LogSnapshotContext {

    /**
     * 单次请求最多采集的快照数，避免批量操作产生过大的日志
     */
    private static final int MAX_SNAPSHOTS = 5;

    private static final ThreadLocal<Map<String, Snapshot>> HOLDER = new ThreadLocal<>();

    private LogSnapshotContext() {
    }

    public static void start() {
        HOLDER.set(new LinkedHashMap<>());
    }

    public static boolean isActive() {
        return HOLDER.get() != null;
    }

    public static void addIfAbsent(Snapshot snapshot) {
        Map<String, Snapshot> map = HOLDER.get();
        if (map == null || snapshot == null || map.size() >= MAX_SNAPSHOTS) {
            return;
        }
        map.putIfAbsent(snapshot.getTable() + "#" + snapshot.getPkValue(), snapshot);
    }

    public static List<Snapshot> getSnapshots() {
        Map<String, Snapshot> map = HOLDER.get();
        return map == null ? new ArrayList<>() : new ArrayList<>(map.values());
    }

    public static void clear() {
        HOLDER.remove();
    }

    /**
     * 一条被修改的数据快照
     */
    public static class Snapshot {

        private final String table;
        private final String pkColumn;
        private final Object pkValue;
        private final Map<String, Object> before;

        public Snapshot(String table, String pkColumn, Object pkValue, Map<String, Object> before) {
            this.table = table;
            this.pkColumn = pkColumn;
            this.pkValue = pkValue;
            this.before = before;
        }

        public String getTable() {
            return table;
        }

        public String getPkColumn() {
            return pkColumn;
        }

        public Object getPkValue() {
            return pkValue;
        }

        public Map<String, Object> getBefore() {
            return before;
        }
    }
}
