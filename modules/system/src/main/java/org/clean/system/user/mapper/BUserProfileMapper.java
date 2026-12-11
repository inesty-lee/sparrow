package org.clean.system.user.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.clean.system.user.entity.BUserProfile;

@Mapper
public interface BUserProfileMapper extends BaseMapper<BUserProfile> {

    @Delete("DELETE FROM b_user_profile WHERE user_id = #{userId}")
    int physicalDeleteByUserId(@Param("userId") Long userId);
}
