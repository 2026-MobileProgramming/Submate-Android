package com.example.submate.data.repository.notification;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;
import com.example.submate.core.util.DateUtil;
import com.example.submate.data.dto.subscribelist.SubscribeResponse;
import com.example.submate.data.local.notification.NotificationDao;
import com.example.submate.data.local.notification.NotificationEntity;
import com.example.submate.data.network.SubscribeApi;
import com.example.submate.domain.model.NotificationItem;
import com.example.submate.domain.model.NotificationType;
import com.example.submate.domain.model.SubscribeCurrency;
import com.example.submate.domain.repository.NotificationRepository;
import com.example.submate.domain.repository.ResultCallback;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.inject.Inject;
import javax.inject.Singleton;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 알림은 항상 서버의 GET /subscriptions 결과로 만듭니다.
 * (구독 목록 화면의 NetworkModule.USE_LOCAL_DATA 설정과 상관없이 서버를 사용합니다)
 */
@Singleton
public class NotificationRepositoryImpl implements NotificationRepository {
    private static final String TAG = "NotificationRepository";
    private static final String NETWORK_ERROR = "네트워크 연결을 확인해주세요.";
    private static final String STORAGE_ERROR = "알림을 저장하지 못했습니다.";

    private final SubscribeApi api;
    private final NotificationDao dao;
    // DB 작업은 요청한 순서대로 하나씩 처리합니다.
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Inject
    public NotificationRepositoryImpl(SubscribeApi api, NotificationDao dao) {
        this.api = api;
        this.dao = dao;
    }

    @Override
    public LiveData<List<NotificationItem>> observeNotifications() {
        return Transformations.map(dao.observeAll(), NotificationRepositoryImpl::toItems);
    }

    @Override
    public void sync(ResultCallback<Void> callback) {
        // 서버에 연결되지 않아도 날짜가 지난 알림은 정리합니다.
        runOnDb(() -> dao.updateForToday(DateUtil.todayEpochDay(), System.currentTimeMillis()), null);
        api.getSubscribeList().enqueue(new Callback<List<SubscribeResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<SubscribeResponse>> call,
                                   @NonNull Response<List<SubscribeResponse>> response) {
                List<SubscribeResponse> body = response.body();
                if (!response.isSuccessful() || body == null) {
                    callback.onError("요청에 실패했습니다. (" + response.code() + ")");
                    return;
                }
                runOnDb(() -> save(body), callback);
            }

            @Override
            public void onFailure(@NonNull Call<List<SubscribeResponse>> call, @NonNull Throwable t) {
                callback.onError(NETWORK_ERROR);
            }
        });
    }

    @Override
    public void markRead(long id) {
        runOnDb(() -> dao.markRead(id, System.currentTimeMillis()), null);
    }

    @Override
    public void markAllRead(List<Long> ids) {
        runOnDb(() -> dao.markAllRead(ids, System.currentTimeMillis()), null);
    }

    @Override
    public void clear() {
        runOnDb(dao::deleteAll, null);
    }

    private void save(List<SubscribeResponse> subscriptions) {
        long today = DateUtil.todayEpochDay();
        List<Long> ids = new ArrayList<>();
        for (SubscribeResponse subscription : subscriptions) {
            ids.add(subscription.id);
        }
        dao.sync(NotificationGenerator.generate(subscriptions, today), ids,
                today, System.currentTimeMillis());
    }

    private void runOnDb(Runnable task, ResultCallback<Void> callback) {
        executor.execute(() -> {
            try {
                task.run();
            } catch (RuntimeException e) {
                Log.e(TAG, "알림 DB 작업 실패", e);
                if (callback != null) {
                    mainHandler.post(() -> callback.onError(STORAGE_ERROR));
                }
                return;
            }
            if (callback != null) {
                mainHandler.post(() -> callback.onSuccess(null));
            }
        });
    }

    private static List<NotificationItem> toItems(List<NotificationEntity> entities) {
        List<NotificationItem> items = new ArrayList<>();
        for (NotificationEntity entity : entities) {
            items.add(new NotificationItem(entity.id, NotificationType.valueOf(entity.type),
                    entity.serviceName, entity.targetEpochDay, entity.daysLeft,
                    parseCurrency(entity.currency), entity.amount, entity.isRead));
        }
        return items;
    }

    private static SubscribeCurrency parseCurrency(String name) {
        try {
            return SubscribeCurrency.valueOf(name);
        } catch (IllegalArgumentException e) {
            return SubscribeCurrency.KRW;
        }
    }
}
