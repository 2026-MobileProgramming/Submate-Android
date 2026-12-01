package com.example.submate.presentation.notification.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.submate.domain.model.NotificationItem;
import com.example.submate.domain.model.NotificationSettings;
import com.example.submate.domain.repository.NotificationRepository;
import com.example.submate.domain.repository.NotificationSettingRepository;
import com.example.submate.domain.repository.ResultCallback;
import dagger.hilt.android.lifecycle.HiltViewModel;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;

/**
 * 알림 화면의 알림 목록과 읽음 처리를 관리합니다.
 * 설정 탭 > 알림 설정에서 OFF로 바꾼 종류의 알림은 저장은 하되 보여주지 않으므로, 다시 ON으로 바꾸면 보입니다.
 */
@HiltViewModel
public class NotificationViewModel extends ViewModel {
    private final NotificationRepository repository;
    private final LiveData<List<NotificationItem>> savedNotifications;
    private final LiveData<NotificationSettings> settings;
    private final MediatorLiveData<List<NotificationItem>> notifications = new MediatorLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    @Inject
    public NotificationViewModel(NotificationRepository repository,
                                 NotificationSettingRepository settingRepository) {
        this.repository = repository;
        savedNotifications = repository.observeNotifications();
        settings = settingRepository.observeSettings();
        notifications.addSource(savedNotifications, list -> updateNotifications());
        notifications.addSource(settings, value -> updateNotifications());
        sync();
    }

    public LiveData<List<NotificationItem>> getNotifications() {
        return notifications;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    /** 메시지를 보여준 뒤 호출해서 화면 회전 시 다시 뜨지 않게 합니다. */
    public void clearErrorMessage() {
        errorMessage.setValue(null);
    }

    public void markRead(NotificationItem item) {
        if (!item.isRead()) {
            repository.markRead(item.getId());
        }
    }

    /** 지금 화면에 보이는 알림만 모두 읽음 처리합니다. */
    public void markAllRead() {
        List<NotificationItem> visible = notifications.getValue();
        if (visible == null) {
            return;
        }
        List<Long> ids = new ArrayList<>();
        for (NotificationItem item : visible) {
            ids.add(item.getId());
        }
        repository.markAllRead(ids);
    }

    /** 알림과 설정 값을 모두 불러온 뒤, 설정에서 켜둔 종류의 알림만 전달합니다. */
    private void updateNotifications() {
        List<NotificationItem> saved = savedNotifications.getValue();
        NotificationSettings current = settings.getValue();
        if (saved == null || current == null) {
            return;
        }
        List<NotificationItem> visible = new ArrayList<>();
        for (NotificationItem item : saved) {
            if (current.isEnabled(item.getType())) {
                visible.add(item);
            }
        }
        notifications.setValue(visible);
    }

    private void sync() {
        repository.sync(new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                // 목록은 notifications(LiveData)로 전달됩니다.
            }

            @Override
            public void onError(String message) {
                errorMessage.setValue(message);
            }
        });
    }
}
