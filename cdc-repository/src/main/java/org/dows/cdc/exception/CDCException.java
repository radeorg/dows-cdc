package org.dows.cdc.exception;

import org.dows.framework.api.StatusCode;
import org.dows.framework.api.exceptions.BaseException;

/**
 * @author runsix
 */
public class CDCException extends BaseException {
    private static final long serialVersionUID = -2331222370818608486L;

    public CDCException(String msg) {
        super(msg);
    }

    public CDCException(Integer code, String msg) {
        super(code, msg);
    }

    public CDCException(Throwable throwable) {
        super(throwable);
    }

    public CDCException(StatusCode statusCode) {
        super(statusCode);
    }

    public CDCException(StatusCode statusCode, Exception exception) {
        super(statusCode, exception);
    }

    public CDCException(StatusCode statusCode, String msg) {
        super(statusCode, msg);
    }

    public CDCException(StatusCode statusCode, Object[] args, String message) {
        super(statusCode, args, message);
    }

    public CDCException(StatusCode statusCode, Object[] args, String message, Throwable cause) {
        super(statusCode, args, message, cause);
    }
}
