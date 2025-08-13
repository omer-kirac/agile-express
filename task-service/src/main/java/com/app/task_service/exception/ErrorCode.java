package com.app.task_service.exception;

public enum ErrorCode {
    // Validation Errors (1000-1999)
    TASK_VALIDATION_ERROR("TASK-001", "Task validasyon hatası"),
    TASK_ASSIGNMENT_REQUIRED("TASK-002", "Task için kişi ataması gerekiyor"),

    // Business Logic Errors (2000-2999)
    TASK_ALREADY_EXISTS("BUS-001", "Bu isimde bir task zaten mevcut"),
    TASK_NOT_FOUND("BUS-002", "Task bulunamadı"),
    SPRINT_NOT_FOUND("BUS-003", "Sprint bulunamadı"),
    PROJECT_NOT_FOUND("BUS-004", "Proje bulunamadı"),
    INVALID_TASK_STATUS("BUS-005", "Geçersiz task durumu"),
    INVALID_TASK_ASSIGNMENT("BUS-006", "Geçersiz task ataması"),

    // Authorization Errors (3000-3999)
    UNAUTHORIZED_ACCESS("AUTH-001", "Bu işlemi gerçekleştirmek için yetkiniz bulunmamaktadır"),
    UNAUTHORIZED_TASK_UPDATE("AUTH-002", "Her kullanıcı sadece kendine ait görevin durumunu güncelleyebilir"),
    UNAUTHORIZED_TASK_MANAGEMENT("AUTH-003", "Bunun için yetkiniz bulunmamakta"),

    // System Errors (5000-5999)
    INTERNAL_SERVER_ERROR("SYS-001", "Beklenmeyen bir hata oluştu. Lütfen daha sonra tekrar deneyiniz");

    private final String code;
    private final String defaultMessage;

    ErrorCode(String code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public String getCode() {
        return code;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
