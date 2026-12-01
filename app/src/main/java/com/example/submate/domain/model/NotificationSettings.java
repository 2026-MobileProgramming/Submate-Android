package com.example.submate.domain.model;

/** 알림 설정 값 묶음 (기본값은 모두 켜짐) */
public class NotificationSettings {
    private final boolean pushEnabled;
    private final boolean paymentEnabled;
    private final boolean expiringEnabled;
    private final boolean trialEnabled;

    public NotificationSettings(boolean pushEnabled, boolean paymentEnabled,
                                boolean expiringEnabled, boolean trialEnabled) {
        this.pushEnabled = pushEnabled;
        this.paymentEnabled = paymentEnabled;
        this.expiringEnabled = expiringEnabled;
        this.trialEnabled = trialEnabled;
    }

    public boolean isEnabled(NotificationType type) {
        switch (type) {
            case PUSH:
                return pushEnabled;
            case PAYMENT:
                return paymentEnabled;
            case EXPIRING:
                return expiringEnabled;
            case TRIAL:
            default:
                return trialEnabled;
        }
    }
}
