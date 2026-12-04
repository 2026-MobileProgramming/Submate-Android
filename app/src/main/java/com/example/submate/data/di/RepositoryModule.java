package com.example.submate.data.di;

import com.example.submate.data.network.NetworkModule;
import com.example.submate.data.repository.auth.AuthRepositoryImpl;
import com.example.submate.data.repository.exchangerate.ExchangeRateRepositoryImpl;
import com.example.submate.data.repository.installedapp.InstalledAppRepositoryImpl;
import com.example.submate.data.repository.payment.PaymentRepositoryImpl;
import com.example.submate.data.repository.notification.NotificationRepositoryImpl;
import com.example.submate.data.repository.notification.NotificationSettingRepositoryImpl;
import com.example.submate.data.repository.subscribelist.SubscribeRepositoryImpl;
import com.example.submate.data.repository.user.UserRepositoryImpl;
import com.example.submate.data.service.auth.AuthService;
import com.example.submate.data.service.auth.AuthServiceImpl;
import com.example.submate.data.service.exchangerate.ExchangeRateService;
import com.example.submate.data.service.exchangerate.ExchangeRateServiceImpl;
import com.example.submate.data.service.installedapp.InstalledAppService;
import com.example.submate.data.service.installedapp.InstalledAppServiceImpl;
import com.example.submate.data.service.payment.PaymentService;
import com.example.submate.data.service.payment.PaymentServiceImpl;
import com.example.submate.data.service.subscribelist.SubscribeLocalServiceImpl;
import com.example.submate.data.service.subscribelist.SubscribeService;
import com.example.submate.data.service.subscribelist.SubscribeServiceImpl;
import com.example.submate.data.service.user.UserService;
import com.example.submate.data.service.user.UserServiceImpl;
import com.example.submate.domain.repository.AuthRepository;
import com.example.submate.domain.repository.ExchangeRateRepository;
import com.example.submate.domain.repository.InstalledAppRepository;
import com.example.submate.domain.repository.PaymentRepository;
import com.example.submate.domain.repository.NotificationRepository;
import com.example.submate.domain.repository.NotificationSettingRepository;
import com.example.submate.domain.repository.SubscribeRepository;
import com.example.submate.domain.repository.UserRepository;
import javax.inject.Provider;
import javax.inject.Singleton;
import dagger.Binds;
import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public abstract class RepositoryModule {
    @Provides
    @Singleton
    static SubscribeService provideSubscribeService(
            Provider<SubscribeServiceImpl> remoteService,
            Provider<SubscribeLocalServiceImpl> localService) {
        return NetworkModule.USE_LOCAL_DATA ? localService.get() : remoteService.get();
    }

    @Binds
    @Singleton
    public abstract SubscribeRepository bindSubscribeRepository(SubscribeRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract ExchangeRateService bindExchangeRateService(ExchangeRateServiceImpl implementation);

    @Binds
    @Singleton
    public abstract ExchangeRateRepository bindExchangeRateRepository(ExchangeRateRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract InstalledAppService bindInstalledAppService(InstalledAppServiceImpl implementation);

    @Binds
    @Singleton
    public abstract InstalledAppRepository bindInstalledAppRepository(InstalledAppRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract PaymentService bindPaymentService(PaymentServiceImpl implementation);

    @Binds
    @Singleton
    public abstract PaymentRepository bindPaymentRepository(PaymentRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract AuthService bindAuthService(AuthServiceImpl implementation);

    @Binds
    @Singleton
    public abstract AuthRepository bindAuthRepository(AuthRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract UserService bindUserService(UserServiceImpl implementation);

    @Binds
    @Singleton
    public abstract UserRepository bindUserRepository(UserRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract NotificationSettingRepository bindNotificationSettingRepository(NotificationSettingRepositoryImpl implementation);

    @Binds
    @Singleton
    public abstract NotificationRepository bindNotificationRepository(NotificationRepositoryImpl implementation);
}
