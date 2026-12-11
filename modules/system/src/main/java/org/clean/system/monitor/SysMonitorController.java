package org.clean.system.monitor;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mybatisflex.core.paginate.Page;
import io.micrometer.core.instrument.Measurement;
import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.search.Search;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.core.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 运行监控：读取 Micrometer 指标（与 /actuator/prometheus 同源），
 * 汇总为后台「运行监控」页面需要的结构化数据。
 *
 * <p>说明：数据来自<b>当前实例</b>；集群部署时如需全局视图请接入
 * Prometheus + Grafana（见 deploy/monitoring）。
 *
 * <p>安全：接口由 {@code @SaCheckPermission("system:monitor:view")} 注解校验。
 */
@Slf4j
@RestController
@RequestMapping("/system/monitor")
@RequiredArgsConstructor
@Tag(name = "运行监控")
public class SysMonitorController {

    /** Top 接口统计返回条数 */
    private static final int TOP_LIMIT = 10;

    private final MeterRegistry meterRegistry;

    @GetMapping("/overview")
    @SaCheckPermission("system:monitor:view")
    @Operation(summary = "运行监控总览（JVM / CPU / 数据库连接池 / 接口统计）")
    public R<Map<String, Object>> overview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("instance", instanceInfo());
        data.put("cpu", cpuInfo());
        data.put("memory", memoryInfo());
        data.put("threads", threadsInfo());
        data.put("classes", classesInfo());
        data.put("gc", gcInfo());
        data.put("disk", diskInfo());
        data.put("db", dbInfo());
        data.put("http", httpInfo());
        return R.ok(data);
    }

    // ==================== 各分区 ====================

    private Map<String, Object> instanceInfo() {
        Map<String, Object> map = new LinkedHashMap<>();
        RuntimeMXBean runtime = ManagementFactory.getRuntimeMXBean();
        map.put("pid", runtime.getName().split("@")[0]);
        map.put("host", safeHostName());
        map.put("os", System.getProperty("os.name") + " " + System.getProperty("os.version"));
        map.put("arch", System.getProperty("os.arch"));
        map.put("jvm", System.getProperty("java.vm.name") + " " + System.getProperty("java.version"));
        map.put("cpuCores", Runtime.getRuntime().availableProcessors());
        map.put("startTime", LocalDateTime.ofInstant(
                Instant.ofEpochMilli(runtime.getStartTime()), ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        map.put("uptimeSeconds", runtime.getUptime() / 1000);
        return map;
    }

    private String safeHostName() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown";
        }
    }

    private Map<String, Object> cpuInfo() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("systemUsage", round(gaugeSum("system.cpu.usage") * 100));
        map.put("processUsage", round(gaugeSum("process.cpu.usage") * 100));
        double load = ManagementFactory.getOperatingSystemMXBean().getSystemLoadAverage();
        map.put("loadAverage", load < 0 ? null : round(load));
        return map;
    }

    private Map<String, Object> memoryInfo() {
        double heapUsed = gaugeSum("jvm.memory.used", "area", "heap");
        double heapMax = gaugeSum("jvm.memory.max", "area", "heap");
        double heapCommitted = gaugeSum("jvm.memory.committed", "area", "heap");
        double nonHeapUsed = gaugeSum("jvm.memory.used", "area", "nonheap");

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("heapUsed", toMb(heapUsed));
        map.put("heapMax", toMb(heapMax));
        map.put("heapCommitted", toMb(heapCommitted));
        map.put("nonHeapUsed", toMb(nonHeapUsed));
        map.put("usagePercent", heapMax > 0 ? round(heapUsed / heapMax * 100) : 0);
        return map;
    }

    private Map<String, Object> threadsInfo() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("live", (long) gaugeSum("jvm.threads.live"));
        map.put("peak", (long) gaugeSum("jvm.threads.peak"));
        map.put("daemon", (long) gaugeSum("jvm.threads.daemon"));
        return map;
    }

    private Map<String, Object> classesInfo() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("loaded", (long) gaugeSum("jvm.classes.loaded"));
        map.put("unloaded", (long) gaugeSum("jvm.classes.unloaded"));
        return map;
    }

    private Map<String, Object> gcInfo() {
        double[] gc = timerAgg("jvm.gc.pause");
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("pauseCount", (long) gc[0]);
        map.put("pauseTotalMs", round(gc[1] * 1000));
        map.put("maxPauseMs", round(gc[2] * 1000));
        return map;
    }

    private Map<String, Object> diskInfo() {
        Map<String, Object> map = new LinkedHashMap<>();
        AtomicReference<String> path = new AtomicReference<>("—");
        double free = 0;
        double total = 0;
        for (Meter meter : meterRegistry.find("disk.free").meters()) {
            String p = meter.getId().getTag("path");
            if (p != null) {
                path.set(p);
            }
            for (Measurement m : meter.measure()) {
                free += m.getValue();
            }
            break; // 默认只登记应用工作目录一个路径，取首个即可
        }
        for (Meter meter : meterRegistry.find("disk.total").meters()) {
            for (Measurement m : meter.measure()) {
                total += m.getValue();
            }
            break;
        }
        map.put("path", normalizePath(path.get()));
        map.put("free", toMb(free));
        map.put("total", toMb(total));
        map.put("usagePercent", total > 0 ? round((total - free) / total * 100) : 0);
        return map;
    }

    private Map<String, Object> dbInfo() {
        double active = gaugeSum("hikaricp.connections.active");
        double idle = gaugeSum("hikaricp.connections.idle");
        double max = gaugeSum("hikaricp.connections.max");
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("active", (long) active);
        map.put("idle", (long) idle);
        map.put("max", (long) max);
        map.put("pending", (long) gaugeSum("hikaricp.connections.pending"));
        map.put("usagePercent", max > 0 ? round(active / max * 100) : 0);
        return map;
    }

    private Map<String, Object> httpInfo() {
        Map<String, TimerStat> byEndpoint = new LinkedHashMap<>();
        double totalCount = 0;
        double totalTime = 0;
        double maxTime = 0;
        double errorCount = 0;

        for (Meter meter : meterRegistry.find("http.server.requests").meters()) {
            if (!(meter instanceof Timer timer)) {
                continue;
            }
            String uri = meter.getId().getTag("uri");
            String method = meter.getId().getTag("method");
            String status = meter.getId().getTag("status");
            double count = timer.count();
            double totalSeconds = timer.totalTime(TimeUnit.SECONDS);
            double maxSeconds = timer.max(TimeUnit.SECONDS);

            totalCount += count;
            totalTime += totalSeconds;
            maxTime = Math.max(maxTime, maxSeconds);
            if (status != null && status.charAt(0) >= '4') {
                errorCount += count;
            }

            String key = method + " " + uri;
            TimerStat stat = byEndpoint.computeIfAbsent(key, k -> new TimerStat(method, uri));
            stat.count += count;
            stat.totalMs += totalSeconds * 1000;
            stat.maxMs = Math.max(stat.maxMs, maxSeconds * 1000);
        }

        List<Map<String, Object>> top = new ArrayList<>();
        byEndpoint.values().stream()
                .sorted(Comparator.comparingDouble((TimerStat s) -> s.count).reversed())
                .limit(TOP_LIMIT)
                .forEach(s -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("uri", s.uri);
                    item.put("method", s.method);
                    item.put("count", (long) s.count);
                    item.put("avgMs", s.count > 0 ? round(s.totalMs / s.count) : 0);
                    item.put("maxMs", round(s.maxMs));
                    top.add(item);
                });

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("totalRequests", (long) totalCount);
        map.put("errorRequests", (long) errorCount);
        map.put("avgMs", totalCount > 0 ? round(totalTime * 1000 / totalCount) : 0);
        map.put("maxMs", round(maxTime * 1000));
        map.put("top", top);
        return map;
    }

    // ==================== Micrometer 取值助手 ====================

    /** 汇总同一指标名下所有匹配 meter 的单值测量（用于 Gauge） */
    private double gaugeSum(String name, String... tagPairs) {
        Search search = buildSearch(name, tagPairs);
        double total = 0;
        for (Meter meter : search.meters()) {
            for (Measurement m : meter.measure()) {
                total += m.getValue();
            }
        }
        return total;
    }

    /** 汇总 Timer 指标：[count, totalSeconds, maxSeconds] */
    private double[] timerAgg(String name, String... tagPairs) {
        Search search = buildSearch(name, tagPairs);
        double count = 0;
        double totalSeconds = 0;
        double maxSeconds = 0;
        for (Meter meter : search.meters()) {
            if (meter instanceof Timer t) {
                count += t.count();
                totalSeconds += t.totalTime(TimeUnit.SECONDS);
                maxSeconds = Math.max(maxSeconds, t.max(TimeUnit.SECONDS));
            }
        }
        return new double[]{count, totalSeconds, maxSeconds};
    }

    private Search buildSearch(String name, String... tagPairs) {
        Search search = meterRegistry.find(name);
        for (int i = 0; i + 1 < tagPairs.length; i += 2) {
            search = search.tag(tagPairs[i], tagPairs[i + 1]);
        }
        return search;
    }

    private double toMb(double bytes) {
        return round(bytes / 1024 / 1024);
    }

    /** 规整 Micrometer 登记的磁盘路径（默认值形如 "D:\\project\\sparrow\\." 或 "./"） */
    private String normalizePath(String path) {
        if (path == null) {
            return "—";
        }
        String p = path;
        while (p.endsWith("\\.") || p.endsWith("/.")) {
            p = p.substring(0, p.length() - 2);
        }
        while (p.length() > 1 && (p.endsWith("\\") || p.endsWith("/"))) {
            p = p.substring(0, p.length() - 1);
        }
        return p.isEmpty() ? "—" : p;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    /** 单接口聚合统计 */
    private static class TimerStat {
        private final String method;
        private final String uri;
        private double count;
        private double totalMs;
        private double maxMs;

        private TimerStat(String method, String uri) {
            this.method = method;
            this.uri = uri;
        }
    }
}
