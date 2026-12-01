package com.example.submate.presentation.notification.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.submate.domain.model.NotificationItem;
import com.example.submate.domain.repository.NotificationRepository;
import com.example.submate.domain.repository.ResultCallback;
import dagger.hilt.android.lifecycle.HiltViewModel;
import java.util.List;
import javax.inject.Inject;

/** 알림 화면의 알림 목록과 읽음 처리를 관리합니다. */
@HiltViewModel
public class NotificationViewModel extends ViewModel {
    private final NotificationRepository repository;
    private final LiveData<List<NotificationItem>> notifications;
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    @Inject
    public NotificationViewModel(NotificationRepository repository) {
        this.repository = repository;
        notifications = repository.observeNotifications();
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

    public void markAllRead() {
        repository.markAllRead();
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
