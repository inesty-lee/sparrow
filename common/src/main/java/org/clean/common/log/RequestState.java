package org.clean.common.log;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 请求结果
 */
@Getter
@RequiredArgsConstructor
public enum RequestState {

	ERROR(0, "错误"),
	NORMAL(1, "正常");

	private final Integer state;
	private final String desc;

}
