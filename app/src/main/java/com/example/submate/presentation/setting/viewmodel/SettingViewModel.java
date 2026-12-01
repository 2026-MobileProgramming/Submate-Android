package com.example.submate.presentation.setting.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.submate.data.dto.user.UserMeResponse;
import com.example.submate.domain.repository.AuthRepository;
import com.example.submate.domain.repository.NotificationRepository;
import com.example.submate.domain.repository.ResultCallback;
import com.example.submate.domain.repository.UserRepository;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/** 설정 탭(계정, 내 구독 현황)에서 사용하는 내 정보 상태를 관리합니다. */
@HiltViewModel
public class SettingViewModel extends ViewModel {
    private static final String NICKNAME_PATTERN = "^[가-힣a-zA-Z0-9]{1,8}$";

    private final UserRepository userRepository;
    private final AuthRepository authRepository;
    private final NotificationRepository notificationRepository;
    private final MutableLiveData<UserMeResponse> userInfo = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> accountDeleted = new MutableLiveData<>(false);
    private boolean isUpdatingNickname = false;
    private boolean isDeletingAccount = false;

    @Inject
    public SettingViewModel(UserRepository userRepository, AuthRepository authRepository,
                            NotificationRepository notificationRepository) {
        this.userRepository = userRepository;
        this.authRepository = authRepository;
        this.notificationRepository = notificationRepository;
    }

    public LiveData<UserMeResponse> getUserInfo() {
        return userInfo;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    /** 회원 탈퇴가 끝나면 true */
    public LiveData<Boolean> getAccountDeleted() {
        return accountDeleted;
    }

    /** 토스트로 보여준 에러 메시지를 비워서 화면 회전 시 다시 뜨지 않게 합니다. */
    public void clearErrorMessage() {
        errorMessage.setValue(null);
    }

    public void loadMyInfo() {
        userRepository.getMyInfo(new ResultCallback<UserMeResponse>() {
            @Override
            public void onSuccess(UserMeResponse result) {
                userInfo.setValue(result);
            }

            @Override
            public void onError(String message) {
                errorMessage.setValue(message);
            }
        });
    }

    /** 로그인 정보와 이 계정의 알림을 기기에서 지웁니다. */
    public void logout() {
        authRepository.logout();
        notificationRepository.clear();
    }

    /** 서버의 계정을 삭제하고, 성공했을 때만 기기에서 로그아웃합니다. */
    public void deleteAccount() {
        if (isDeletingAccount) {
            return;
        }
        isDeletingAccount = true;
        userRepository.deleteMyAccount(new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                logout();
                accountDeleted.setValue(true);
            }

            @Override
            public void onError(String message) {
                isDeletingAccount = false;
                errorMessage.setValue(message);
            }
        });
    }

    /** 닉네임을 수정하고, 성공하면 내 정보를 다시 불러온 뒤 onSuccess를 실행합니다. */
    public void updateNickname(String nickname, Runnable onSuccess) {
        if (!nickname.matches(NICKNAME_PATTERN)) {
            errorMessage.setValue("닉네임은 한글, 영문, 숫자 1~8자만 가능합니다.");
            return;
        }
        if (isUpdatingNickname) {
            return;
        }
        isUpdatingNickname = true;
        userRepository.updateNickname(nickname, new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                isUpdatingNickname = false;
                loadMyInfo();
                onSuccess.run();
            }

            @Override
            public void onError(String message) {
                isUpdatingNickname = false;
                errorMessage.setValue(message);
            }
        });
    }
}
