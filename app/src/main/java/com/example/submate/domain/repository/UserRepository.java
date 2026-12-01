package com.example.submate.domain.repository;

import com.example.submate.data.dto.user.UserMeResponse;

public interface UserRepository {
    void getMyInfo(ResultCallback<UserMeResponse> callback);

    void updateNickname(String nickname, ResultCallback<Void> callback);
}
