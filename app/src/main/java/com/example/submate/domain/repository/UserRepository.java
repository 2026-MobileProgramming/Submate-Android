package com.example.submate.domain.repository;

import com.example.submate.data.dto.user.UserMeResponse;

public interface UserRepository {
    void getMyInfo(ResultCallback<UserMeResponse> callback);

    void updateNickname(String nickname, ResultCallback<Void> callback);

    /** 회원 탈퇴 (서버의 계정을 삭제합니다) */
    void deleteMyAccount(ResultCallback<Void> callback);
}
