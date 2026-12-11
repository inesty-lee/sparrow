package org.clean.common.log;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;


@Data
public class SysLogDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	@Schema(name = "租户ID")
	private Long tenantId;
	@Schema(name = "操作用户ID")
	private Long operatorId;
	@Schema(name = "操作用户名称")
	private String operator;
	@Schema(name = "日志类型,0操作日志1登录日志")
	private String logType = LogType.OPERATE.getCode();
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
	private String requestParams;
	@Schema(name = "修改前数据(JSON)")
	private String beforeParams;
	@Schema(name = "修改后数据(JSON)")
	private String afterParams;
	@Schema(name = "响应结果(JSON)")
	private String responseResult;
	@Schema(name = "操作目标类型，如：user,role,menu等")
	private String targetType;
	@Schema(name = "操作目标ID")
	private String targetId;
	@Schema(name = "关联附件ID，用于记录文件上传/下载/导出等操作")
	private Long attachmentId;
	@Schema(name = "模块名称")
	private String moduleName;
	@Schema(name = "类名称")
	private String className;
	@Schema(name = "方法名称")
	private String methodName;

	/**
	 * 创建操作日志
	 */
	public static SysLogDTO createOperateLog() {
		SysLogDTO dto = new SysLogDTO();
		dto.setLogType(LogType.OPERATE.getCode());
		return dto;
	}

	/**
	 * 创建登录日志
	 */
	public static SysLogDTO createLoginLog() {
		SysLogDTO dto = new SysLogDTO();
		dto.setLogType(LogType.LOGIN.getCode());
		dto.setOperateType(OperateType.LOGIN.ordinal());
		return dto;
	}
}
