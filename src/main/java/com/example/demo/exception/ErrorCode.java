package com.example.demo.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {

    UNAUTHORIZED(1007, "You have no permission", HttpStatus.FORBIDDEN),
    UNAUTHENTICATED(1006, "Unauthenticated", HttpStatus.UNAUTHORIZED),
    USER_NOT_EXITED(1004, "User not exited", HttpStatus.NOT_FOUND),
    USER_EXITED(1005, "User exited", HttpStatus.BAD_REQUEST),
    INVALID_KEY(4004, "Invalid massage key.", HttpStatus.BAD_REQUEST),
    USERNAME_INVALID(1044, "Username must have 3 -> 20 characters.", HttpStatus.BAD_REQUEST),
    PASSWORD_INVALID(1045, "Password must be at least 8 characters.", HttpStatus.BAD_REQUEST),
    UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR);

    ErrorCode(int code, String massage, HttpStatusCode statusCode) {
        this.code = code;
        this.massage = massage;
        this.statusCode = statusCode;
    }

    private final int code;
    private final String massage;
    private final HttpStatusCode statusCode;
}
