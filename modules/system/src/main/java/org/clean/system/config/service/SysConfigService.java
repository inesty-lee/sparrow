package org.clean.system.config.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.system.config.entity.SysConfig;

/**
 * 系统参数配置服务
 */
public interface SysConfigService {

    /** 分页查询 */
    Page<SysConfig> page(Page<SysConfig> page, String keyword);

    /**
     * 按键读取参数值（业务代码获取运行参数的入口）
     * @param key 参数键
     * @param defaultValue 未配置时返回的默认值
     */
    String getValue(String key, String defaultValue);

    /** 新增（key 同租户内唯一） */
    void save(SysConfig config);

    /** 修改 */
    void update(SysConfig config);

    /** 删除 */
    void delete(Long id);
}
