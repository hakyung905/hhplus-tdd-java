package io.hhplus.tdd;

public enum ErrorCode {
    USER_NOT_FOUND(400, "사용자를 찾을 수 없습니다."),
    INVALID_AMOUNT(400, "금액이 올바르지 않습니다."),
    INSUFFICIENT_POINT(400, "포인트가 부족합니다.");

    private final int status;
    private final String message;

    ErrorCode(int status, String message) {
        this.status = status;
        this.message = message;
    }
    public int getStatus() { return status; }
    public String getMessage() { return message; }
}
