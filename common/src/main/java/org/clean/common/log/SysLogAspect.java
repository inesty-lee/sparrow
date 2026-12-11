package org.clean.common.log;

import cn.hutool.core.util.URLUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.clean.common.core.R;
import org.clean.common.core.ResultCode;
import org.clean.common.log.snapshot.LogSnapshotContext;
import org.clean.common.log.snapshot.LogSnapshotStore;
import org.clean.common.secure.AuthContextHolder;
import org.clean.common.secure.SessionUser;
import org.clean.common.secure.TenantContextHolder;
import org.clean.common.utils.SpringContextHolder;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.*;

/**
 * 操作日志使用spring event异步入库
 */
@Aspect
@Component
@Slf4j
public class SysLogAspect {

    /**
     * 请求参数最大长度
     */
    private static final int MAX_PARAM_LENGTH = 20000;
    
    /**
     * 响应结果最大长度
     */
    private static final int MAX_RESULT_LENGTH = 2000;

    @Resource
    private LogSnapshotStore logSnapshotStore;

    @Around("@annotation(syslog)")
    @SneakyThrows
    public Object around(ProceedingJoinPoint point, OperateType.Log syslog) {
        // 发送异步日志事件
        Long startTime = System.currentTimeMillis();
        SysLogDTO dto = buildSysLog(point, syslog);
        // 修改类操作开启前后快照上下文，MyBatis 更新拦截器会把修改前的整行数据采集进来
        boolean needSnapshot = syslog.operateType() == OperateType.UPDATE;
        boolean snapshotOwner = needSnapshot && !LogSnapshotContext.isActive();
        if (snapshotOwner) {
            LogSnapshotContext.start();
        }
        Object obj = null;
        try {
            // 执行接口代码
            obj = point.proceed();
        } catch (Exception e) {
            dto.setRequestState(RequestState.ERROR.getState());
            dto.setException(e.getMessage());
            throw e;
        } finally {
            // 记录响应结果
            processResponse(dto, obj, syslog);
            
            if (obj instanceof R) {
                R<?> res = (R<?>) obj;
                if (Objects.equals(res.getCode(), ResultCode.BIZ_ERROR.getCode())) {
                    dto.setRequestState(RequestState.ERROR.getState());
                    dto.setException(res.getMessage());
                }
            }
            if (needSnapshot) {
                fillSnapshot(dto, snapshotOwner);
            }
            Long endTime = System.currentTimeMillis();
            dto.setCostTime(endTime - startTime);
            // ps: 异步操作之后，sa-token会丢失上下文，所有当前用户信息必须在此之前获取
            SpringContextHolder.publishEvent(new SysLogEvent(dto));
        }
        return obj;
    }

    /**
     * 细化模块名称：模块-目标类型（如 hro-roster），避免所有 hro 操作只显示一个 hro
     */
    private String buildModuleName(String module, String targetType) {
        if (!StringUtils.hasText(targetType)) {
            return module;
        }
        return StringUtils.hasText(module) ? module + "-" + targetType : targetType;
    }

    /**
     * 查询修改后的数据并写入日志，与修改前快照组成前后对比
     */
    private void fillSnapshot(SysLogDTO dto, boolean snapshotOwner) {
        try {
            if (!snapshotOwner) {
                return;
            }
            List<LogSnapshotContext.Snapshot> snapshots = LogSnapshotContext.getSnapshots();
            if (snapshots.isEmpty()) {
                return;
            }
            // 请求失败时不查修改后数据，直接把修改前后都置为旧值
            boolean success = !Objects.equals(dto.getRequestState(), RequestState.ERROR.getState());
            List<Map<String, Object>> beforeList = new ArrayList<>();
            List<Map<String, Object>> afterList = new ArrayList<>();
            for (LogSnapshotContext.Snapshot snapshot : snapshots) {
                Map<String, Object> after = success
                        ? logSnapshotStore.load(snapshot.getTable(), snapshot.getPkColumn(), snapshot.getPkValue())
                        : snapshot.getBefore();
                beforeList.add(snapshotRow(snapshot, snapshot.getBefore()));
                afterList.add(snapshotRow(snapshot, after != null ? after : snapshot.getBefore()));
            }
            dto.setBeforeParams(JSON.toJSONString(beforeList));
            dto.setAfterParams(JSON.toJSONString(afterList));
        } catch (Exception e) {
            log.warn("写入修改前后快照失败", e);
        } finally {
            if (snapshotOwner) {
                LogSnapshotContext.clear();
            }
        }
    }

    private Map<String, Object> snapshotRow(LogSnapshotContext.Snapshot snapshot, Map<String, Object> data) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("table", snapshot.getTable());
        row.put("id", snapshot.getPkValue());
        row.put("data", data);
        return row;
    }

    public SysLogDTO buildSysLog(ProceedingJoinPoint point, OperateType.Log sysLog) {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) Objects
                    .requireNonNull(RequestContextHolder.getRequestAttributes())).getRequest();
            SysLogDTO dto = new SysLogDTO();
            dto.setRequestState(RequestState.NORMAL.getState());
            dto.setRemoteAddr(JakartaServletUtil.getClientIP(request));

            dto.setRequestUri(URLUtil.getPath(request.getRequestURI()));
            dto.setRequestMethod(request.getMethod());
            dto.setUserAgent(request.getHeader(HttpHeaders.USER_AGENT));
            dto.setOperator(getOperator());
            dto.setOperatorId(getOperatorId());
            // 租户ID必须在当前请求线程获取，异步写日志时登录上下文已丢失
            dto.setTenantId(TenantContextHolder.getCurrentTenantId());
            dto.setTitle(sysLog.title());
            dto.setOperateType(sysLog.operateType().ordinal());
            
            // 设置模块名称和目标类型（模块细化为 模块-目标类型，如 hro-roster）
            String moduleName = buildModuleName(sysLog.module(), sysLog.targetType());
            if (StringUtils.hasText(moduleName)) {
                dto.setModuleName(moduleName);
            }
            if (StringUtils.hasText(sysLog.targetType())) {
                dto.setTargetType(sysLog.targetType());
            }
            
            // 设置类名和方法名
            MethodSignature signature = (MethodSignature) point.getSignature();
            dto.setClassName(point.getTarget().getClass().getName());
            dto.setMethodName(signature.getMethod().getName());
            
            // 记录请求参数
            if (sysLog.saveRequestParams()) {
                String params = getRequestParams(point, request, sysLog.excludeParams());
                dto.setRequestParams(params);
                
                // 尝试从参数中提取目标ID
                extractTargetId(dto, params, point.getArgs());
            }
            
            return dto;
        } catch (Exception e) {
            log.error("生成日志失败", e);
            return new SysLogDTO();
        }
    }

    /**
     * 获取请求参数
     */
    private String getRequestParams(ProceedingJoinPoint point, HttpServletRequest request, String[] excludeParams) {
        try {
            Map<String, Object> paramMap = new LinkedHashMap<>();
            
            // 1. 获取URL参数
            Map<String, String[]> parameterMap = request.getParameterMap();
            if (parameterMap != null && !parameterMap.isEmpty()) {
                for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
                    String key = entry.getKey();
                    if (!isExcluded(key, excludeParams)) {
                        String[] values = entry.getValue();
                        paramMap.put(key, values.length == 1 ? values[0] : values);
                    }
                }
            }
            
            // 2. 获取方法参数
            MethodSignature signature = (MethodSignature) point.getSignature();
            String[] paramNames = signature.getParameterNames();
            Object[] args = point.getArgs();
            
            if (paramNames != null && args != null) {
                for (int i = 0; i < paramNames.length; i++) {
                    String paramName = paramNames[i];
                    Object arg = args[i];
                    
                    // 跳过排除的参数
                    if (isExcluded(paramName, excludeParams)) {
                        continue;
                    }
                    
                    // 跳过不需要记录的类型
                    if (arg instanceof HttpServletRequest || 
                        arg instanceof HttpServletResponse) {
                        continue;
                    }
                    
                    // 处理文件上传
                    if (arg instanceof MultipartFile) {
                        MultipartFile file = (MultipartFile) arg;
                        Map<String, Object> fileInfo = new HashMap<>();
                        fileInfo.put("fileName", file.getOriginalFilename());
                        fileInfo.put("fileSize", file.getSize());
                        fileInfo.put("contentType", file.getContentType());
                        paramMap.put(paramName, fileInfo);
                        continue;
                    }
                    
                    // 处理文件数组
                    if (arg instanceof MultipartFile[]) {
                        List<Map<String, Object>> fileList = new ArrayList<>();
                        for (MultipartFile file : (MultipartFile[]) arg) {
                            Map<String, Object> fileInfo = new HashMap<>();
                            fileInfo.put("fileName", file.getOriginalFilename());
                            fileInfo.put("fileSize", file.getSize());
                            fileList.add(fileInfo);
                        }
                        paramMap.put(paramName, fileList);
                        continue;
                    }
                    
                    // 普通参数
                    if (arg != null) {
                        // 如果是对象，需要过滤敏感字段
                        if (!arg.getClass().isPrimitive() && 
                            !(arg instanceof String) && 
                            !(arg instanceof Number) &&
                            !(arg instanceof Boolean)) {
                            arg = filterSensitiveFields(arg, excludeParams);
                        }
                        paramMap.put(paramName, arg);
                    }
                }
            }
            
            if (paramMap.isEmpty()) {
                return null;
            }
            
            String json = JSON.toJSONString(paramMap);
            // 限制长度
            if (json.length() > MAX_PARAM_LENGTH) {
                json = json.substring(0, MAX_PARAM_LENGTH) + "...(truncated)";
            }
            return json;
        } catch (Exception e) {
            log.warn("获取请求参数失败", e);
            return null;
        }
    }

    /**
     * 过滤敏感字段
     */
    private Object filterSensitiveFields(Object obj, String[] excludeParams) {
        try {
            String json = JSON.toJSONString(obj);
            JSONObject jsonObj = JSON.parseObject(json);
            for (String field : excludeParams) {
                if (jsonObj.containsKey(field)) {
                    jsonObj.put(field, "******");
                }
            }
            return jsonObj;
        } catch (Exception e) {
            return obj;
        }
    }

    /**
     * 处理响应结果
     */
    private void processResponse(SysLogDTO dto, Object result, OperateType.Log sysLog) {
        if (result == null) {
            return;
        }
        
        try {
            // 记录响应结果
            if (sysLog.saveResponseResult()) {
                String json = JSON.toJSONString(result);
                if (json.length() > MAX_RESULT_LENGTH) {
                    json = json.substring(0, MAX_RESULT_LENGTH) + "...(truncated)";
                }
                dto.setResponseResult(json);
            }
            
            // 如果是文件操作，提取文件ID
            if (sysLog.isFileOperation() && result instanceof R) {
                R<?> r = (R<?>) result;
                if (r.getData() != null) {
                    extractAttachmentId(dto, r.getData());
                }
            }
            
            // 从响应结果中提取目标ID（如果之前没有提取到）
            if (dto.getTargetId() == null && result instanceof R) {
                R<?> r = (R<?>) result;
                if (r.getData() != null) {
                    extractTargetIdFromResponse(dto, r.getData());
                }
            }
        } catch (Exception e) {
            log.warn("处理响应结果失败", e);
        }
    }

    /**
     * 从参数中提取目标ID
     */
    private void extractTargetId(SysLogDTO dto, String params, Object[] args) {
        try {
            if (params == null) {
                return;
            }
            JSONObject jsonObj = JSON.parseObject(params);
            
            // 常见的ID字段名
            String[] idFields = {"id", "ids", "userId", "roleId", "menuId", "deptId", "attachmentId"};
            for (String field : idFields) {
                if (jsonObj.containsKey(field)) {
                    Object value = jsonObj.get(field);
                    if (value != null) {
                        dto.setTargetId(String.valueOf(value));
                        return;
                    }
                }
            }
            
            // 从方法参数中查找带有id字段的对象
            for (Object arg : args) {
                if (arg != null && !arg.getClass().isPrimitive()) {
                    try {
                        String argJson = JSON.toJSONString(arg);
                        JSONObject argObj = JSON.parseObject(argJson);
                        for (String field : idFields) {
                            if (argObj.containsKey(field)) {
                                Object value = argObj.get(field);
                                if (value != null) {
                                    dto.setTargetId(String.valueOf(value));
                                    return;
                                }
                            }
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        } catch (Exception e) {
            // 忽略提取失败
        }
    }

    /**
     * 从响应结果中提取目标ID
     */
    private void extractTargetIdFromResponse(SysLogDTO dto, Object data) {
        try {
            String json = JSON.toJSONString(data);
            JSONObject jsonObj = JSON.parseObject(json);
            
            String[] idFields = {"id", "userId", "roleId", "menuId", "deptId"};
            for (String field : idFields) {
                if (jsonObj.containsKey(field)) {
                    Object value = jsonObj.get(field);
                    if (value != null) {
                        dto.setTargetId(String.valueOf(value));
                        return;
                    }
                }
            }
        } catch (Exception e) {
            // 忽略提取失败
        }
    }

    /**
     * 提取附件ID
     */
    private void extractAttachmentId(SysLogDTO dto, Object data) {
        try {
            String json = JSON.toJSONString(data);
            JSONObject jsonObj = JSON.parseObject(json);
            
            String[] idFields = {"id", "attachmentId", "fileId"};
            for (String field : idFields) {
                if (jsonObj.containsKey(field)) {
                    Object value = jsonObj.get(field);
                    if (value != null) {
                        dto.setAttachmentId(Long.parseLong(String.valueOf(value)));
                        return;
                    }
                }
            }
        } catch (Exception e) {
            // 忽略提取失败
        }
    }

    /**
     * 检查参数是否应被排除
     */
    private boolean isExcluded(String paramName, String[] excludeParams) {
        if (excludeParams == null || excludeParams.length == 0) {
            return false;
        }
        String lowerParam = paramName.toLowerCase();
        for (String exclude : excludeParams) {
            if (lowerParam.contains(exclude.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private static Long getOperatorId() {
        return getUser().getUserId();
    }

    private String getOperator() {
        return getUser().getRealName();
    }

    private static SessionUser getUser() {
        SessionUser user = null;
        try {
            user = AuthContextHolder.getUser();
        } catch (Exception e) {
            log.info("获取用户信息失败：{}", e.toString());
        }
        // 已登录用户直接返回
        if (user != null) {
            return user;
        }
        // 免登录接口（@SaIgnore）或非HTTP请求场景，返回匿名用户
        SessionUser sessionUser = new SessionUser();
        sessionUser.setUserId(-99L);
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (null != requestAttributes) {
            HttpServletRequest request = ((ServletRequestAttributes) Objects.requireNonNull(requestAttributes)).getRequest();
            String clientIP = JakartaServletUtil.getClientIP(request);
            sessionUser.setNickname(clientIP);
            sessionUser.setRealName(clientIP);
        } else {
            sessionUser.setNickname("未知访客");
            sessionUser.setRealName("未知访客");
        }
        return sessionUser;
    }
}
