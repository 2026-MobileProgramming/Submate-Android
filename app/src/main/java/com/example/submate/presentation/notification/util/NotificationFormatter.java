package com.example.submate.presentation.notification.util;

import com.example.submate.core.util.DateUtil;
import com.example.submate.domain.model.NotificationItem;
import com.example.submate.domain.model.NotificationType;
import com.example.submate.domain.model.SubscribeCurrency;
import com.example.submate.presentation.subscribelist.util.SubscribeFormatter;

/** 알림을 화면에 보여줄 문구로 바꿔줍니다. */
public final class NotificationFormatter {
    private NotificationFormatter() {
    }

    public static String formatTitle(NotificationItem item) {
        String service = "[" + item.getServiceName() + "] ";
        boolean isDueDay = item.getDaysLeft() == 0;
        if (item.getType() == NotificationType.TRIAL) {
            return service + (isDueDay
                    ? "무료 체험 종료일이에요."
                    : "무료 체험 기간이 " + item.getDaysLeft() + "일 남았어요.");
        }
        return service + (isDueDay
                ? "오늘 결제돼요."
                : "결제일이 " + item.getDaysLeft() + "일 남았어요.");
    }

    /** ex) (10/11) ₩7,450 결제 예정이에요 / (10/11) 체험 종료 후 자동으로 결제될 수 있어요 */
    public static String formatDescription(NotificationItem item) {
        String date = "(" + DateUtil.formatMonthDay(item.getTargetEpochDay()) + ") ";
        if (item.getType() == NotificationType.TRIAL) {
            return date + "체험 종료 후 자동으로 결제될 수 있어요";
        }
        if (item.getCurrency() == SubscribeCurrency.FREE_TRIAL || item.getAmount() <= 0) {
            return date + "결제 예정이에요";
        }
        return date + SubscribeFormatter.formatPrice(item.getCurrency(), item.getAmount())
                + " 결제 예정이에요";
    }
}
