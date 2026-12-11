package org.clean.system.dept.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.clean.common.core.BaseEntity;
import org.clean.system.dept.enums.DeptLevelEnum;
import org.clean.system.dept.enums.DeptStatusEnum;
import org.clean.system.dept.enums.DeptTypeEnum;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Table("sys_dept")
@Data(staticConstructor = "create")
@Accessors(chain = true)
public class SysDept extends BaseEntity<SysDept> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    @Schema(description = "父部门ID")
    private Long parentId;

    @Schema(description = "部门名称")
    private String deptName;

    @Schema(description = "部门简称")
    private String deptShortName;

    @Schema(description = "部门编码")
    private String deptCode;

    @Schema(description = "部门类型：1-行政 2-业务 3-项目 4-分公司 5-子公司")
    private DeptTypeEnum deptType;

    @Schema(description = "部门层级：1级总部 2级中心 3级部门 4级小组")
    private DeptLevelEnum deptLevel;

    @Schema(description = "负责人")
    private String leader;

    @Schema(description = "部门负责人ID")
    private Long leaderUserId;

    @Schema(description = "负责人姓名")
    private String leaderName;

    @Schema(description = "分管领导ID")
    private Long chargeUserId;

    @Schema(description = "分管领导姓名")
    @Column(ignore = true)
    private String chargeUserName;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "部门主管ID（审批流部门负责人）")
    private Long leaderId;

    @Schema(description = "显示顺序")
    private Integer sort;

    @Schema(description = "状态：0-禁用，1-启用")
    private DeptStatusEnum status;

    @Schema(description = "子部门")
    @Column(ignore = true)
    private List<SysDept> children;

}
