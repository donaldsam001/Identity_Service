package com.example.demo.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {
    UNAUTHENTICATED(1006, "Unauthenticated"),
    USER_NOT_EXITED(1004, "User not exited"),
    USER_EXITED(1005, "User exited"),
    INVALID_KEY(4004, "Invalid massage key."),
    USERNAME_INVALID(1044, "Username must have 3 -> 20 characters."),
    PASSWORD_INVALID(1045, "Password must be at least 8 characters."),
    UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error");

    ErrorCode(int code, String massage) {
        this.code = code;
        this.massage = massage;
    }

    private final int code;
    private final String massage;
}
