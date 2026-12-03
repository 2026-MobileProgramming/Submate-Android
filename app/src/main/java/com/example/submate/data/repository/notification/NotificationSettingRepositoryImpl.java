package com.example.submate.data.repository.notification;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.submate.data.local.NotificationSettingDataStore;
import com.example.submate.domain.model.NotificationSettings;
import com.example.submate.domain.model.NotificationType;
import com.example.submate.domain.repository.NotificationSettingRepository;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.schedulers.Schedulers;

@Singleton
public class NotificationSettingRepositoryImpl implements NotificationSettingRepository {
    private static final String TAG = "NotificationSetting";

    private final NotificationSettingDataStore dataStore;
    private final MutableLiveData<NotificationSettings> settings = new MutableLiveData<>();

    @Inject
    public NotificationSettingRepositoryImpl(NotificationSettingDataStore dataStore) {
        this.dataStore = dataStore;
        // 앱이 살아있는 동안 DataStore 값이 바뀔 때마다 LiveData로 전달합니다.
        dataStore.observeSettings()
                .subscribeOn(Schedulers.io())
                .subscribe(settings::postValue, e -> Log.e(TAG, "알림 설정 읽기 실패", e));
    }

    @Override
    public LiveData<NotificationSettings> observeSettings() {
        return settings;
    }

    @Override
    public void setEnabled(NotificationType type, boolean enabled) {
        dataStore.setEnabled(type, enabled)
                .subscribeOn(Schedulers.io())
                .subscribe(prefs -> { }, e -> Log.e(TAG, "알림 설정 저장 실패", e));
    }
}
