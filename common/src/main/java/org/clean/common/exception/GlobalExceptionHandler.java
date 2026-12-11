package org.clean.common.exception;

import cn.dev33.satoken.exception.DisableServiceException;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.core.R;
import org.clean.common.core.ResultCode;
import org.apache.ibatis.exceptions.PersistenceException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
@Hidden
public class GlobalExceptionHandler {

    /** MySQL 长度超限错误信息中的列名，如 "column 'customer_contact_phone'" */
    private static final Pattern DATA_TOO_LONG_COLUMN_PATTERN = Pattern.compile("column '([^']+)'");

    /**
     * 业务异常处理
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.OK)
    public R<?> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("业务异常: {} - {}", request.getRequestURI(), e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }

    /**
     * 参数校验异常处理 - @RequestBody
     */
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();
        StringBuilder sb = new StringBuilder();
        for (FieldError fieldError : fieldErrors) {
            sb.append(fieldError.getField()).append(": ").append(fieldError.getDefaultMessage()).append("; ");
        }
        String message = sb.toString();
        log.warn("参数校验失败: {}", message);
        return R.fail(ResultCode.VALIDATION_FAILED.getCode(), message);
    }

    /**
     * 静态资源/接口不存在：返回 404 而不是系统内部错误（500）
     * （如生产关闭 API 文档后访问 /v3/api-docs、或访问不存在的路径）
     */
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public R<?> handleNoResourceFound(NoResourceFoundException e, HttpServletRequest request) {
        log.debug("资源不存在: {}", request.getRequestURI());
        return R.fail(HttpStatus.NOT_FOUND.value(), "请求的资源不存在");
    }


    @ExceptionHandler(value = MaxUploadSizeExceededException.class)
    public void handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e, HttpServletRequest request,
                                                     jakarta.servlet.http.HttpServletResponse response) {
        log.warn("文件大小超出限制: {}", request.getRequestURI());
        try {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            String json = String.format(
                    "{\"code\":422,\"message\":\"文件大小超出限制\",\"timestamp\":%d}",
                    System.currentTimeMillis()
            );
            response.getWriter().write(json);
        } catch (Exception ex) {
            log.error("写入响应失败", ex);
        }
    }

    /**
     * 参数校验异常处理 - 表单
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<?> handleBindException(BindException e) {
        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();
        StringBuilder sb = new StringBuilder();
        for (FieldError fieldError : fieldErrors) {
            sb.append(fieldError.getField()).append(": ").append(fieldError.getDefaultMessage()).append("; ");
        }
        String message = sb.toString();
        log.warn("参数绑定失败: {}", message);
        return R.fail(ResultCode.VALIDATION_FAILED.getCode(), message);
    }

    /**
     * 非法参数异常处理
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<?> handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest request) {
        log.warn("非法参数: {} - {}", request.getRequestURI(), e.getMessage());
        return R.fail(ResultCode.BAD_REQUEST.getCode(), e.getMessage());
    }

    /**
     * 数据库长度超限统一处理（MySQL: Data too long for column）
     * 同时覆盖 Spring 翻译后的 DataIntegrityViolationException 与 MyBatis 原始 PersistenceException 两种包装链路
     */
    @ExceptionHandler({DataIntegrityViolationException.class, PersistenceException.class})
    @ResponseStatus(HttpStatus.OK)
    public R<?> handleDataException(Exception e, HttpServletRequest request) {
        String column = resolveDataTooLongColumn(e);
        if (column != null) {
            log.warn("字段长度超限: {} - 列名[{}]", request.getRequestURI(), column);
            return R.fail(ResultCode.VALIDATION_FAILED.getCode(), "字段长度超限["+ column +"]");
        }
        log.error("数据访问异常: {} - {}", request.getRequestURI(), e.getMessage(), e);
        return R.fail(ResultCode.INTERNAL_SERVER_ERROR.getCode(), "系统内部错误");
    }

    /**
     * 沿异常链查找长度超限根因并提取超限列名；非长度超限异常返回 null
     */
    private static String resolveDataTooLongColumn(Throwable throwable) {
        for (Throwable cause = throwable; cause != null; cause = cause.getCause()) {
            String message = cause.getMessage();
            if (message != null && message.contains("Data too long for column")) {
                Matcher matcher = DATA_TOO_LONG_COLUMN_PATTERN.matcher(message);
                return matcher.find() ? matcher.group(1) : "";
            }
        }
        return null;
    }

    /**
     * 运行时异常处理
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public R<?> handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        log.error("运行时异常: {} - {}", request.getRequestURI(), e.getMessage(), e);
        return R.fail(ResultCode.INTERNAL_SERVER_ERROR.getCode(), "系统内部错误");
    }

    /**
     * 通用异常处理
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public R<?> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常: {} - {}", request.getRequestURI(), e.getMessage(), e);
        return R.fail(ResultCode.INTERNAL_SERVER_ERROR.getCode(), "系统繁忙，请稍后重试");
    }

    @ExceptionHandler(value = NotLoginException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public R<?> NotLoginExceptionHandler(NotLoginException e) {
        String type = e.getType();
        log.info("用户登录异常{}",e.getMessage());
        return switch (type) {
            case NotLoginException.NOT_TOKEN, NotLoginException.INVALID_TOKEN -> R.fail("登录令牌无效");
            case NotLoginException.TOKEN_TIMEOUT -> R.fail("登录超时,请重新登录");
            case NotLoginException.BE_REPLACED -> R.fail("您的账户已在另一台设备上登录，如非本人操作，请立即修改密码");
            case NotLoginException.KICK_OUT -> R.fail("已被系统强制下线");
            default -> R.fail("当前用户未登录");
        };
    }

    @ExceptionHandler(value = NotPermissionException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public R<?> NotPermissionExceptionHandler(NotPermissionException e) {
        log.info("用户无操作权限{}",e.getMessage());
        return R.fail("此账号无操作权限");
    }

    @ExceptionHandler(value = DisableServiceException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public R<?> handlerDisableLoginException(DisableServiceException e) {
        log.info("此账号已被禁止访问服务{}",e.getMessage());
        return R.fail("此账号已被禁止访问服务");
    }



}