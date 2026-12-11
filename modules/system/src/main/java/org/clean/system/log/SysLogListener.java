package org.clean.system.log;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.clean.common.log.SysLogDTO;
import org.clean.common.log.SysLogEvent;
import org.clean.system.log.service.SysOperLogService;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;


@Slf4j
@Component
@RequiredArgsConstructor
public class SysLogListener {

	private final SysOperLogService logService;

	@Async
	@Order
	@EventListener(SysLogEvent.class)
	public void saveSysLog(SysLogEvent event) {
		try {
			SysLogDTO sysLog = (SysLogDTO) event.getSource();
			logService.saveLog(sysLog);
		}catch (Exception e) {
			log.error("保存日志失败\n{}",e.toString());
		}
	}

}
