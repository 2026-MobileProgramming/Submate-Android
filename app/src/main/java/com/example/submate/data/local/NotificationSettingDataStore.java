package com.example.submate.data.local;

import android.content.Context;

import androidx.datastore.preferences.core.MutablePreferences;
import androidx.datastore.preferences.core.Preferences;
import androidx.datastore.preferences.core.PreferencesKeys;
import androidx.datastore.preferences.rxjava3.RxPreferenceDataStoreBuilder;
import androidx.datastore.rxjava3.RxDataStore;

import com.example.submate.domain.model.NotificationSettings;
import com.example.submate.domain.model.NotificationType;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;

/** 알림 설정 값을 기기 안(Preferences DataStore)에 저장합니다. */
@Singleton
public class NotificationSettingDataStore {
    private static final String DATASTORE_NAME = "notification_settings";

    private static final Preferences.Key<Boolean> KEY_PUSH = PreferencesKeys.booleanKey("push_enabled");
    private static final Preferences.Key<Boolean> KEY_PAYMENT = PreferencesKeys.booleanKey("payment_enabled");
    private static final Preferences.Key<Boolean> KEY_EXPIRING = PreferencesKeys.booleanKey("expiring_enabled");
    private static final Preferences.Key<Boolean> KEY_TRIAL = PreferencesKeys.booleanKey("trial_enabled");

    // DataStore는 같은 파일에 대해 앱 전체에서 한 개만 만들어야 합니다. (@Singleton)
    private final RxDataStore<Preferences> dataStore;

    @Inject
    public NotificationSettingDataStore(@ApplicationContext Context context) {
        dataStore = new RxPreferenceDataStoreBuilder(context, DATASTORE_NAME).build();
    }

    public Flowable<NotificationSettings> observeSettings() {
        return dataStore.data().map(prefs -> new NotificationSettings(
                getOrDefault(prefs, KEY_PUSH),
                getOrDefault(prefs, KEY_PAYMENT),
                getOrDefault(prefs, KEY_EXPIRING),
                getOrDefault(prefs, KEY_TRIAL)));
    }

    public Single<Preferences> setEnabled(NotificationType type, boolean enabled) {
        Preferences.Key<Boolean> key = keyOf(type);
        return dataStore.updateDataAsync(prefs -> {
            MutablePreferences mutablePreferences = prefs.toMutablePreferences();
            mutablePreferences.set(key, enabled);
            return Single.just(mutablePreferences);
        });
    }

    private static boolean getOrDefault(Preferences prefs, Preferences.Key<Boolean> key) {
        Boolean value = prefs.get(key);
        return value == null || value;
    }

    private static Preferences.Key<Boolean> keyOf(NotificationType type) {
        switch (type) {
            case PUSH:
                return KEY_PUSH;
            case PAYMENT:
                return KEY_PAYMENT;
            case EXPIRING:
                return KEY_EXPIRING;
            case TRIAL:
            default:
                return KEY_TRIAL;
        }
    }
}
