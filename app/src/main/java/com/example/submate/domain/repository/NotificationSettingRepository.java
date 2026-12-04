package com.example.submate.domain.repository;

import androidx.lifecycle.LiveData;

import com.example.submate.domain.model.NotificationSettings;
import com.example.submate.domain.model.NotificationType;

public interface NotificationSettingRepository {
    LiveData<NotificationSettings> observeSettings();

    void setEnabled(NotificationType type, boolean enabled);
}
