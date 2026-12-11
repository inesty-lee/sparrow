package org.clean.system.user.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.clean.system.user.entity.SysUserSocial;

@Mapper
public interface SysUserSocialMapper extends BaseMapper<SysUserSocial> {

    @Delete("DELETE FROM sys_user_social WHERE user_id = #{userId}")
    int physicalDeleteByUserId(@Param("userId") Long userId);
}
