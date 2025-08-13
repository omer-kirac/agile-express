package com.app.sprint_service.exception;

public enum ErrorCode {

    // Kaynak bulunamadı hataları
    SPRINT_NOT_FOUND("RES_001", "Belirtilen sprint bulunamadı"),
    PROJECT_SPRINTS_NOT_FOUND("RES_002", "Belirtilen projeye ait sprint bulunamadı"),

    // İş mantığı hataları
    DUPLICATE_SPRINT_NAME("BUS_001", "Aynı isimde sprint var"),
    INVALID_DATE_RANGE("BUS_002", "Sprint başlangıç tarihi bitiş tarihinden sonra olamaz");

    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
