package org.clean.system.log.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.Table;
import com.mybatisflex.core.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 系统请求日志
 */
@EqualsAndHashCode(callSuper = true)
@Data(staticConstructor = "create")
@Accessors(chain = true)
@Table("sys_log")
public class SysLog extends Model<SysLog> {

	@Serial
	private static final long serialVersionUID = 1L;

	@Id
	private Long id;
	@Schema(name = "租户ID")
	@Column(tenantId = true)
	private Long tenantId;
	@Schema(name = "操作用户ID")
	private Long operatorId;
	@Schema(name = "操作用户名称")
	private String operator;
	@Schema(name = "日志类型,0操作日志1登录日志")
	private String logType;
	@Schema(name = "操作类型，详见OperateType")
	private Integer operateType;
	@Schema(name = "日志标题")
	private String title;
	@Schema(name = "操作ip地址")
	private String remoteAddr;
	@Schema(name = "用户代理")
	private String userAgent;
	@Schema(name = "请求uri")
	private String requestUri;
	@Schema(name = "操作方式")
	private String requestMethod;
	@Schema(name = "方法执行时间")
	private Long costTime;
	@Schema(name = "请求状态：0错误1正常")
	private Integer requestState;
	@Schema(name = "异常信息")
	private String exception;
	@Schema(name = "创建时间")
	private LocalDateTime createTime;
	
	// ======== 新增字段 ========
	@Schema(name = "请求参数(JSON)")
	@Column("request_params")
	private String requestParams;
	@Schema(name = "修改前数据(JSON)")
	@Column("before_params")
	private String beforeParams;
	@Schema(name = "修改后数据(JSON)")
	@Column("after_params")
	private String afterParams;
	@Schema(name = "响应结果(JSON)")
	@Column("response_result")
	private String responseResult;
	@Schema(name = "操作目标类型，如：user,role,menu等")
	@Column("target_type")
	private String targetType;
	@Schema(name = "操作目标ID")
	@Column("target_id")
	private String targetId;
	@Schema(name = "关联附件ID，用于记录文件上传/下载/导出等操作")
	@Column("attachment_id")
	private Long attachmentId;
	@Schema(name = "模块名称")
	@Column("module_name")
	private String moduleName;
	@Schema(name = "类名称")
	@Column("class_name")
	private String className;
	@Schema(name = "方法名称")
	@Column("method_name")
	private String methodName;
}
