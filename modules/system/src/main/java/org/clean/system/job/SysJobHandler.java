package org.clean.system.job;

/**
 * 定时任务处理器接口。
 *
 * <p>业务任务实现本接口并注册为 Spring Bean（Bean 名即 sys_job.handler_name），
 * 由定时任务管理模块按 cron 动态调度；任务的业务逻辑仍写在各自 Service 中，
 * 处理器只做一层薄调用，便于任务管理页统一启停/执行/看日志。
 */
public interface SysJobHandler {

    /** 处理器说明（任务管理页下拉展示） */
    String desc();

    /**
     * 执行任务
     * @param param 任务参数（sys_job.param，由任务配置传入）
     * @return 执行结果描述（写入执行日志）
     */
    String execute(String param) throws Exception;
}
