package org.clean.system.wechat.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.clean.system.wechat.entity.SysWechatMaterial;

@Mapper
public interface SysWechatMaterialMapper extends BaseMapper<SysWechatMaterial> {

    @Delete("DELETE FROM sys_wechat_material WHERE id = #{id}")
    int physicalDeleteById(@Param("id") Long id);
}
