package org.clean.system.role.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import com.mybatisflex.core.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.clean.system.role.enums.DataScopeEnum;

import java.io.Serial;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data(staticConstructor = "create")
@Accessors(chain = true)
@Table("sys_role")
public class SysRole extends Model<SysRole> {

	@Serial
	private static final long serialVersionUID = 1L;
	@Id
	private Long id;

	@Schema(description = "角色名称")
	private String roleName;

	@Schema(description = "角色编码")
	private String roleCode;

	@Schema(description = "角色描述")
	private String roleDesc;

	@Schema(description = "数据权限范围: 1-全部, 2-本部门, 3-本部门及下级, 4-仅本人, 5-自定义")
	private DataScopeEnum dataScope;

	private LocalDateTime createTime;

}
