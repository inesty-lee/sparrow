package org.clean.system.sms.provider;

import lombok.Getter;

@Getter
public class SmsSendException extends RuntimeException {

    private final String errorCode;

    public SmsSendException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public SmsSendException(String message) {
        this(null, message);
    }
}
