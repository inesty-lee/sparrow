package org.clean.system.user.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.clean.system.user.entity.BUserMembership;

import java.util.Collection;

@Mapper
public interface BUserMembershipMapper extends BaseMapper<BUserMembership> {

    @Delete("DELETE FROM b_user_membership WHERE user_id = #{userId}")
    int physicalDeleteByUserId(@Param("userId") Long userId);

    @Delete("<script>DELETE FROM b_user_membership WHERE user_id = #{userId} AND tenant_id NOT IN "
            + "<foreach collection='tenantIds' item='tenantId' open='(' separator=',' close=')'>#{tenantId}</foreach></script>")
    int physicalDeleteByUserIdAndTenantNotIn(@Param("userId") Long userId,
                                             @Param("tenantIds") Collection<Long> tenantIds);
}
