package com.example.submate.data.local.notification;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;
import java.util.List;

@Dao
public abstract class NotificationDao {
    @Query("SELECT * FROM notifications "
            + "ORDER BY isRead ASC, readAt DESC, targetEpochDay ASC, id ASC")
    public abstract LiveData<List<NotificationEntity>> observeAll();

    @Query("UPDATE notifications SET isRead = 1, readAt = :now WHERE id = :id AND isRead = 0")
    public abstract void markRead(long id, long now);

    @Query("UPDATE notifications SET isRead = 1, readAt = :now WHERE id IN (:ids) AND isRead = 0")
    public abstract void markAllRead(List<Long> ids, long now);

    @Query("DELETE FROM notifications")
    public abstract void deleteAll();

    /** 날이 바뀌어 문구가 맞지 않게 된 안 읽은 알림을 이전 알림으로 보내고, 남은 일수를 다시 계산합니다. */
    @Transaction
    public void updateForToday(long today, long now) {
        expire(today, now);
        updateDaysLeft(today);
    }

    /** 서버 구독 목록으로 새로 만든 알림(candidates)을 저장된 알림에 반영합니다. */
    @Transaction
    public void sync(List<NotificationEntity> candidates, List<Long> subscriptionIds,
                     long today, long now) {
        // 삭제된 구독(또는 이전에 로그인한 다른 계정의 구독)의 알림은 지웁니다.
        deleteExceptSubscriptions(subscriptionIds);
        updateForToday(today, now);
        for (NotificationEntity saved : getUnread()) {
            NotificationEntity latest = find(candidates, saved);
            if (latest == null) {
                // 결제일이 바뀌었거나 해지되어 더 이상 맞지 않는 알림
                delete(saved);
            } else {
                saved.serviceName = latest.serviceName;
                saved.currency = latest.currency;
                saved.amount = latest.amount;
                update(saved);
            }
        }
        // 이미 저장된 알림은 무시되므로 읽음 상태가 유지됩니다.
        insertIfAbsent(candidates);
    }

    private static NotificationEntity find(List<NotificationEntity> list, NotificationEntity target) {
        for (NotificationEntity entity : list) {
            if (entity.isSameNotification(target)) {
                return entity;
            }
        }
        return null;
    }

    @Query("UPDATE notifications SET isRead = 1, readAt = :now WHERE isRead = 0 "
            + "AND ((dueDay = 0 AND targetEpochDay <= :today) OR targetEpochDay < :today)")
    protected abstract void expire(long today, long now);

    @Query("UPDATE notifications SET daysLeft = targetEpochDay - :today WHERE isRead = 0")
    protected abstract void updateDaysLeft(long today);

    @Query("DELETE FROM notifications WHERE subscriptionId NOT IN (:subscriptionIds)")
    protected abstract void deleteExceptSubscriptions(List<Long> subscriptionIds);

    @Query("SELECT * FROM notifications WHERE isRead = 0")
    protected abstract List<NotificationEntity> getUnread();

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract void insertIfAbsent(List<NotificationEntity> entities);

    @Update
    protected abstract void update(NotificationEntity entity);

    @Delete
    protected abstract void delete(NotificationEntity entity);
}
