package org.clean.system.log.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 日志响应VO
 */
@Data
@Schema(description = "系统日志信息")
public class SysLogVO {

    @Schema(description = "日志ID")
    private Long id;

    @Schema(description = "操作用户ID")
    private Long operatorId;

    @Schema(description = "操作用户名称")
    private String operator;

    @Schema(description = "日志类型：0-操作日志，1-登录日志")
    private String logType;

    @Schema(description = "日志类型名称")
    private String logTypeName;

    @Schema(description = "操作类型")
    private Integer operateType;

    @Schema(description = "操作类型名称")
    private String operateTypeName;

    @Schema(description = "日志标题")
    private String title;

    @Schema(description = "操作IP地址")
    private String remoteAddr;

    @Schema(description = "用户代理")
    private String userAgent;

    @Schema(description = "请求URI")
    private String requestUri;

    @Schema(description = "操作方式")
    private String requestMethod;

    @Schema(description = "方法执行时间（毫秒）")
    private Long costTime;

    @Schema(description = "请求状态：0-错误，1-正常")
    private Integer requestState;

    @Schema(description = "请求状态名称")
    private String requestStateName;

    @Schema(description = "异常信息")
    private String exception;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    // ======== 新增字段 ========
    @Schema(description = "请求参数(JSON)")
    private String requestParams;

    @Schema(description = "修改前数据(JSON)")
    private String beforeParams;

    @Schema(description = "修改后数据(JSON)")
    private String afterParams;

    @Schema(description = "响应结果(JSON)")
    private String responseResult;

    @Schema(description = "操作目标类型")
    private String targetType;

    @Schema(description = "操作目标ID")
    private String targetId;

    @Schema(description = "关联附件ID")
    private Long attachmentId;

    @Schema(description = "模块名称")
    private String moduleName;

    @Schema(description = "类名称")
    private String className;

    @Schema(description = "方法名称")
    private String methodName;

    /**
     * 设置日志类型名称
     */
    public void setLogTypeName() {
        if ("0".equals(this.logType)) {
            this.logTypeName = "操作日志";
        } else if ("1".equals(this.logType)) {
            this.logTypeName = "登录日志";
        } else {
            this.logTypeName = "未知";
        }
    }

    /**
     * 设置操作类型名称
     */
    public void setOperateTypeName() {
        switch (this.operateType) {
            case 0:
                this.operateTypeName = "其他";
                break;
            case 1:
                this.operateTypeName = "查询";
                break;
            case 2:
                this.operateTypeName = "新增";
                break;
            case 3:
                this.operateTypeName = "修改";
                break;
            case 4:
                this.operateTypeName = "删除";
                break;
            case 5:
                this.operateTypeName = "导出";
                break;
            case 6:
                this.operateTypeName = "导入";
                break;
            case 7:
                this.operateTypeName = "授权";
                break;
            case 8:
                this.operateTypeName = "登录";
                break;
            case 9:
                this.operateTypeName = "上传";
                break;
            case 10:
                this.operateTypeName = "下载";
                break;
            default:
                this.operateTypeName = "未知";
        }
    }

    /**
     * 设置请求状态名称
     */
    public void setRequestStateName() {
        if (this.requestState == 0) {
            this.requestStateName = "失败";
        } else if (this.requestState == 1) {
            this.requestStateName = "成功";
        } else {
            this.requestStateName = "未知";
        }
    }
}
