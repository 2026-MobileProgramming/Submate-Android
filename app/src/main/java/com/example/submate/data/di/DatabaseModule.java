package com.example.submate.data.di;

import android.content.Context;
import androidx.room.Room;
import com.example.submate.data.local.SubmateDatabase;
import com.example.submate.data.local.notification.NotificationDao;
import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;
import javax.inject.Singleton;

/** Room DB 관련 의존성을 등록하는 모듈입니다. */
@Module
@InstallIn(SingletonComponent.class)
public abstract class DatabaseModule {
    private static final String DATABASE_NAME = "submate.db";

    private DatabaseModule() {
    }

    @Provides
    @Singleton
    static SubmateDatabase provideDatabase(@ApplicationContext Context context) {
        return Room.databaseBuilder(context, SubmateDatabase.class, DATABASE_NAME).build();
    }

    @Provides
    static NotificationDao provideNotificationDao(SubmateDatabase database) {
        return database.notificationDao();
    }
}
