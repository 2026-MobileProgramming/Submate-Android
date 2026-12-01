package com.example.submate.domain.model;

/** 알림 화면에 보여줄 알림 한 건 */
public final class NotificationItem {
    private final long id;
    private final NotificationType type;
    private final String serviceName;
    private final long targetEpochDay;
    private final int daysLeft;
    private final SubscribeCurrency currency;
    private final double amount;
    private final boolean read;

    public NotificationItem(long id, NotificationType type, String serviceName, long targetEpochDay,
                            int daysLeft, SubscribeCurrency currency, double amount, boolean read) {
        this.id = id;
        this.type = type;
        this.serviceName = serviceName;
        this.targetEpochDay = targetEpochDay;
        this.daysLeft = daysLeft;
        this.currency = currency;
        this.amount = amount;
        this.read = read;
    }

    public long getId() {
        return id;
    }

    /** PAYMENT(결제일) 또는 TRIAL(무료 체험 종료) */
    public NotificationType getType() {
        return type;
    }

    public String getServiceName() {
        return serviceName;
    }

    /** 결제일 또는 무료 체험 종료일 (DateUtil의 epochDay) */
    public long getTargetEpochDay() {
        return targetEpochDay;
    }

    /** 결제일/종료일까지 남은 일수. 0이면 당일 */
    public int getDaysLeft() {
        return daysLeft;
    }

    public SubscribeCurrency getCurrency() {
        return currency;
    }

    public double getAmount() {
        return amount;
    }

    public boolean isRead() {
        return read;
    }
}
