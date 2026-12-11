package org.clean.system.user.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.clean.system.user.entity.SysUser;

import java.time.LocalDateTime;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 逻辑删除前释放全局唯一字段，避免已删除账号占用 username/phone。
     */
    @Update("UPDATE sys_user SET username = CONCAT('deleted_', id), phone = NULL, email = NULL WHERE id = #{id}")
    int releaseUniqueFields(@Param("id") Long id);

    /**
     * 清零登录失败次数并解除锁定。
     */
    @Update("UPDATE sys_user SET login_fail_count = 0, lock_until = NULL WHERE id = #{id}")
    int resetLoginLock(@Param("id") Long id);

    /**
     * 累计登录失败次数，达到阈值时同时写入锁定截止时间。
     */
    @Update("<script>UPDATE sys_user SET login_fail_count = #{failCount}" +
            "<if test='lockUntil != null'>, lock_until = #{lockUntil}</if>" +
            " WHERE id = #{id}</script>")
    int updateLoginFailure(@Param("id") Long id,
                           @Param("failCount") int failCount,
                           @Param("lockUntil") LocalDateTime lockUntil);
}
