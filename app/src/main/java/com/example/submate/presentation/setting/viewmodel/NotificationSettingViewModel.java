package com.example.submate.presentation.setting.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.submate.domain.model.NotificationSettings;
import com.example.submate.domain.model.NotificationType;
import com.example.submate.domain.repository.NotificationSettingRepository;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/** 설정 탭 > 알림 설정 화면의 ON/OFF 값을 관리합니다. */
@HiltViewModel
public class NotificationSettingViewModel extends ViewModel {
    private final NotificationSettingRepository repository;

    @Inject
    public NotificationSettingViewModel(NotificationSettingRepository repository) {
        this.repository = repository;
    }

    public LiveData<NotificationSettings> getSettings() {
        return repository.observeSettings();
    }

    public void setEnabled(NotificationType type, boolean enabled) {
        repository.setEnabled(type, enabled);
    }
}
