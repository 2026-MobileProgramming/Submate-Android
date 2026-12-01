package com.example.submate.data.repository.notification;

import com.example.submate.core.util.DateUtil;
import com.example.submate.data.dto.subscribelist.SubscribeResponse;
import com.example.submate.data.local.notification.NotificationEntity;
import com.example.submate.domain.model.NotificationType;
import com.example.submate.domain.model.SubscribeCurrency;
import com.example.submate.domain.model.SubscribeStatus;
import java.util.ArrayList;
import java.util.List;

/**
 * 구독 목록으로 오늘 보여줄 알림을 만듭니다.
 * - trialEndDate가 있으면 무료 체험 알림, 없으면 nextPaymentDate로 결제일 알림
 * - 3일 전부터 하루 전까지는 예정 알림, 당일은 당일 알림 (그 밖의 날은 알림 없음)
 *   정확히 3일 전에 앱을 열지 않았더라도 예정 알림을 놓치지 않도록 1~2일 전에도 만듭니다.
 */
final class NotificationGenerator {
    private static final int NOTIFY_BEFORE_DAYS = 3;

    private NotificationGenerator() {
    }

    static List<NotificationEntity> generate(List<SubscribeResponse> subscriptions, long today) {
        List<NotificationEntity> result = new ArrayList<>();
        for (SubscribeResponse subscription : subscriptions) {
            NotificationEntity entity = create(subscription, today);
            if (entity != null) {
                result.add(entity);
            }
        }
        return result;
    }

    private static NotificationEntity create(SubscribeResponse subscription, long today) {
        if (SubscribeStatus.CANCELED.name().equals(subscription.status)) {
            return null;
        }
        NotificationType type = NotificationType.TRIAL;
        Long target = DateUtil.parseEpochDay(subscription.trialEndDate);
        if (target == null) {
            type = NotificationType.PAYMENT;
            target = DateUtil.parseEpochDay(subscription.nextPaymentDate);
        }
        if (target == null) {
            return null;
        }
        long daysLeft = target - today;
        if (daysLeft < 0 || daysLeft > NOTIFY_BEFORE_DAYS) {
            return null;
        }
        NotificationEntity entity = new NotificationEntity();
        entity.subscriptionId = subscription.id;
        entity.type = type.name();
        entity.targetEpochDay = target;
        entity.dueDay = daysLeft == 0;
        entity.daysLeft = (int) daysLeft;
        entity.serviceName = subscription.serviceName == null ? "" : subscription.serviceName;
        entity.currency = subscription.currency == null
                ? SubscribeCurrency.KRW.name() : subscription.currency;
        entity.amount = subscription.amount;
        return entity;
    }
}
