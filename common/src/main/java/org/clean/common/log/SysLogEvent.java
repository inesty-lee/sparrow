package org.clean.common.log;

import org.springframework.context.ApplicationEvent;


public class SysLogEvent extends ApplicationEvent {
	public SysLogEvent(SysLogDTO source) {
		super(source);
	}

}
