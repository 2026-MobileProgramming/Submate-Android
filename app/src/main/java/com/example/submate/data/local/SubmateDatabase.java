package com.example.submate.data.local;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import com.example.submate.data.local.notification.NotificationDao;
import com.example.submate.data.local.notification.NotificationEntity;

@Database(entities = NotificationEntity.class, version = 1, exportSchema = false)
public abstract class SubmateDatabase extends RoomDatabase {
    public abstract NotificationDao notificationDao();
}
