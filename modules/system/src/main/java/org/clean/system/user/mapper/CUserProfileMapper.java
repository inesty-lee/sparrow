package org.clean.system.user.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.clean.system.user.entity.CUserProfile;

@Mapper
public interface CUserProfileMapper extends BaseMapper<CUserProfile> {

    @Delete("DELETE FROM c_user_profile WHERE user_id = #{userId}")
    int physicalDeleteByUserId(@Param("userId") Long userId);
}
