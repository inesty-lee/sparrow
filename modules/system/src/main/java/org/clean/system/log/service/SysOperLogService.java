package org.clean.system.log.service;


import com.mybatisflex.core.paginate.Page;
import org.clean.common.log.SysLogDTO;
import org.clean.system.log.dto.SysLogQueryDTO;
import org.clean.system.log.vo.SysLogVO;

/**
 * 日志管理服务
 */
public interface SysOperLogService {

    /**
     * 保存日志
     * @param sysLog 日志信息
     */
    void saveLog(SysLogDTO sysLog);

    /**
     * 分页查询日志
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    Page<SysLogVO> pageLog(SysLogQueryDTO queryDTO);

    /**
     * 根据ID查询日志详情
     * @param id 日志ID
     * @return 日志详情
     */
    SysLogVO getLogById(Long id);

    /**
     * 批量删除日志
     * @param ids 日志ID列表
     * @return 是否删除成功
     */
    boolean deleteLogs(Long[] ids);

    /**
     * 清空日志（根据时间范围）
     * @param days 保留最近N天的日志
     * @return 是否清空成功
     */
    boolean clearLogs(Integer days);

    /**
     * 根据日志类型清空日志
     * @param logType 日志类型：0-操作日志，1-登录日志
     * @param days 保留最近N天的日志
     * @return 是否清空成功
     */
    boolean clearLogsByType(String logType, Integer days);
}
