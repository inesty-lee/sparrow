package org.clean.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.clean.common.core.ResultCode;
import org.clean.common.exception.BusinessException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
public class ExceptionUtil {
    public static BusinessException bizException(String message, Object... param) {
        log.error(message + ",时间:{},参数:{}", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")), param);
        return new BusinessException(ResultCode.BIZ_ERROR, message);
    }
}
