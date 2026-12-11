package org.clean.common.log;

import java.lang.annotation.*;

/**
 * 操作类型
 */
public enum OperateType {
    /**
     * 其它
     */
    OTHER,
    /**
     * 查询
     */
    QUERY,
    /**
     * 新增
     */
    INSERT,
    /**
     * 修改
     */
    UPDATE,
    /**
     * 删除
     */
    DELETE,
    /**
     * 导出
     */
    EXPORT,
    /**
     * 导入
     */
    IMPORT,
    /**
     * 授权
     */
    GRANT,
    /**
     * 登录
     */
    LOGIN,
    /**
     * 上传
     */
    UPLOAD,
    /**
     * 下载
     */
    DOWNLOAD,
    ;

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    public static @interface Log {

        /**
         * 日志标题
         */
        String title();
        
        /**
         * 操作类型
         */
        OperateType operateType() default OTHER;
        
        /**
         * 模块名称
         */
        String module() default "";
        
        /**
         * 操作目标类型，如：user,role,menu等
         */
        String targetType() default "";
        
        /**
         * 是否记录请求参数
         */
        boolean saveRequestParams() default true;
        
        /**
         * 是否记录响应结果
         */
        boolean saveResponseResult() default false;
        
        /**
         * 排除的参数名称（不记录到日志中，如密码等敏感信息）
         */
        String[] excludeParams() default {"password", "oldPassword", "newPassword", "confirmPassword"};
        
        /**
         * 是否是文件操作（上传/下载/导出）
         * 如果为true，切面会尝试从响应结果中提取文件ID
         */
        boolean isFileOperation() default false;
        
        /**
         * 文件操作类型：upload/download/export/import
         */
        String fileOperationType() default "";
    }
}
