package com.example.submate.domain.repository;

import com.example.submate.data.dto.auth.LoginResponse;

public interface AuthRepository {
    void sendVerificationCode(String email, String purpose, ResultCallback<Void> callback);

    void verifyCode(String email, String purpose, String code, ResultCallback<Void> callback);

    void signup(String email, String password, String passwordConfirm, String nickname, ResultCallback<Long> callback);

    void login(String email, String password, ResultCallback<LoginResponse> callback);

    void resetPassword(String email, String newPassword, String newPasswordConfirm, ResultCallback<Void> callback);

    /** 기기에 저장된 로그인 정보(토큰)를 지웁니다. */
    void logout();
}