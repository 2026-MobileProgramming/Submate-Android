package com.example.submate.data.repository.notification;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.submate.core.util.DateUtil;
import com.example.submate.data.dto.subscribelist.SubscribeResponse;
import com.example.submate.data.local.notification.NotificationEntity;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class NotificationGeneratorTest {
    private static final long TODAY = DateUtil.parseEpochDay("2026-12-30");

    @Test
    public void trialEndDateTakesPriorityOverPayment() {
        NotificationEntity entity = single(subscription("2027-01-02", "2026-12-30"));
        assertEquals("TRIAL", entity.type);
        assertEquals(3, entity.daysLeft);
        assertFalse(entity.dueDay);
    }

    @Test
    public void paymentWhenNoTrial() {
        NotificationEntity entity = single(subscription(null, "2026-12-30"));
        assertEquals("PAYMENT", entity.type);
        assertEquals(0, entity.daysLeft);
        assertTrue(entity.dueDay);
    }

    @Test
    public void upcomingIsKeptUntilTheDayBefore() {
        assertEquals(2, single(subscription(null, "2027-01-01")).daysLeft);
        assertEquals(1, single(subscription(null, "2026-12-31")).daysLeft);
    }

    @Test
    public void noNotificationOutsideRange() {
        assertTrue(generate(subscription(null, "2027-01-03")).isEmpty());
        assertTrue(generate(subscription(null, "2026-12-29")).isEmpty());
        assertTrue(generate(subscription(null, null)).isEmpty());
        // trialEndDate가 있으면 결제일 알림은 만들지 않습니다.
        assertTrue(generate(subscription("2027-02-01", "2026-12-30")).isEmpty());
    }

    @Test
    public void noNotificationForCanceled() {
        SubscribeResponse subscription = subscription(null, "2026-12-30");
        subscription.status = "CANCELED";
        assertTrue(generate(subscription).isEmpty());
    }

    private static NotificationEntity single(SubscribeResponse subscription) {
        List<NotificationEntity> result = generate(subscription);
        assertEquals(1, result.size());
        return result.get(0);
    }

    private static List<NotificationEntity> generate(SubscribeResponse subscription) {
        return NotificationGenerator.generate(Collections.singletonList(subscription), TODAY);
    }

    private static SubscribeResponse subscription(String trialEndDate, String nextPaymentDate) {
        SubscribeResponse response = new SubscribeResponse();
        response.id = 1;
        response.serviceName = "Netflix";
        response.status = "ACTIVE";
        response.currency = "KRW";
        response.trialEndDate = trialEndDate;
        response.nextPaymentDate = nextPaymentDate;
        return response;
    }
}
