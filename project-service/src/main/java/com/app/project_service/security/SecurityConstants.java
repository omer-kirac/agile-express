package com.app.project_service.security;

public final class SecurityConstants {
    private SecurityConstants() {
        // Utility class'ın instance oluşturulmasını engellemek için private constructor
    }

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_PROJECT_MANAGER = "PROJECT_MANAGER";
    public static final String ROLE_TEAM_LEADER = "TEAM_LEADER";
    public static final String ROLE_TEAM_MEMBER = "TEAM_MEMBER";
}
