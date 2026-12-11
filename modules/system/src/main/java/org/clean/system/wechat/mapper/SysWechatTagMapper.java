package org.clean.system.wechat.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.clean.system.wechat.entity.SysWechatTag;

@Mapper
public interface SysWechatTagMapper extends BaseMapper<SysWechatTag> {

    @Delete("DELETE FROM sys_wechat_tag WHERE account_id = #{accountId} AND tag_id = #{tagId}")
    int physicalDeleteByAccountAndTag(@Param("accountId") Long accountId, @Param("tagId") Long tagId);
}
