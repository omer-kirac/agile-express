package com.app.project_service.exception;

public enum ErrorCode {
    // Kaynak bulunamadı hataları (404)
    PROJECT_NOT_FOUND("RES_001", "Belirtilen proje bulunamadı"),
    PROJECT_MANAGER_NOT_FOUND("RES_002", "{mail} adresine sahip Proje Yöneticisi bulunamadı"),
    TEAM_LEADER_NOT_FOUND("RES_003", "{mail} adresine sahip Takım Lideri bulunamadı"),
    TEAM_MEMBER_NOT_FOUND("RES_004","{mail} adresine sahip Takım Üyesi bulunamadı"),
    
    // İş mantığı hataları
    SPRINT_DATE_INVALID("BUS_001", "Başlangıç tarihi bitiş tarihinden sonra olamaz"),
    UNAUTHORIZED_ACCESS("BUS_002", "Bu işlemi gerçekleştirmek için yetkiniz bulunmamaktadır"),
    MEMBER_ALREADY_EXISTS("BUS_003","Bu kullanıcı zaten projede bulunuyor."),
    INVALID_ROLE("BUS_004", "Kullanıcı gerekli role sahip değil"),

    // Sistem hataları (500)
    INTERNAL_SERVER_ERROR("SYS_001", "İşleminiz gerçekleştirilemedi, lütfen daha sonra tekrar deneyin"),
    USER_SERVICE_UNAVAILABLE("SYS_002", "Kullanıcı servisi şu anda erişilemez"),
    DATABASE_ERROR("SYS_003", "Proje silinirken veritabanı hatası oluştu"),
    EVENT_PUBLISH_ERROR("SYS_004", "Olay yayınlanırken hata oluştu");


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
