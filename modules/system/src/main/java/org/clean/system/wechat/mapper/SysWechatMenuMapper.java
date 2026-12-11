package org.clean.system.wechat.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.clean.system.wechat.entity.SysWechatMenu;

@Mapper
public interface SysWechatMenuMapper extends BaseMapper<SysWechatMenu> {

    /**
     * 线上菜单覆盖本地前，物理清理该应用下的菜单。
     */
    @Delete("DELETE FROM sys_wechat_menu WHERE account_id = #{accountId}")
    int physicalDeleteByAccountId(@Param("accountId") Long accountId);
}
