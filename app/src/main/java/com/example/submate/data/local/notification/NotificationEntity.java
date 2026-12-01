package com.example.submate.data.local.notification;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * 알림 한 건. 같은 구독의 같은 날짜에 대한 같은 시점의 알림은 한 번만 저장됩니다.
 * (앱을 여러 번 열어도 알림이 중복되거나 읽음 상태가 풀리지 않도록)
 */
@Entity(tableName = "notifications",
        indices = @Index(value = {"subscriptionId", "type", "targetEpochDay", "dueDay"}, unique = true))
public class NotificationEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public long subscriptionId;
    /** NotificationType 이름 (PAYMENT, TRIAL) */
    @NonNull
    public String type = "";
    /** 결제일 또는 무료 체험 종료일 */
    public long targetEpochDay;
    /** true: 당일 알림 / false: 3일 전부터의 예정 알림 */
    public boolean dueDay;
    public int daysLeft;
    @NonNull
    public String serviceName = "";
    /** SubscribeCurrency 이름 */
    @NonNull
    public String currency = "";
    public double amount;
    public boolean isRead;
    /** 읽은 시각(ms). 안 읽었으면 0 */
    public long readAt;

    /** 같은 알림인지 (unique index와 같은 기준) */
    public boolean isSameNotification(NotificationEntity other) {
        return subscriptionId == other.subscriptionId
                && type.equals(other.type)
                && targetEpochDay == other.targetEpochDay
                && dueDay == other.dueDay;
    }
}
