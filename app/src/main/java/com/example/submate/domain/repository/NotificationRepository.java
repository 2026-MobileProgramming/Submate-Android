package com.example.submate.domain.repository;

import androidx.lifecycle.LiveData;
import com.example.submate.domain.model.NotificationItem;
import java.util.List;

/** 알림 목록과 읽음 상태를 기기(Room)에 보관합니다. */
public interface NotificationRepository {
    /** 안 읽은 알림이 먼저, 그 다음 최근에 읽은 순서로 전달합니다. */
    LiveData<List<NotificationItem>> observeNotifications();

    /** 서버의 구독 목록을 받아 오늘 기준으로 알림을 새로 만듭니다. callback은 메인 스레드에서 호출됩니다. */
    void sync(ResultCallback<Void> callback);

    void markRead(long id);

    /** ids에 해당하는 알림을 모두 읽음 처리합니다. */
    void markAllRead(List<Long> ids);

    /** 저장된 알림을 모두 지웁니다. (로그아웃 시 다음 계정에 보이지 않도록) */
    void clear();
}
