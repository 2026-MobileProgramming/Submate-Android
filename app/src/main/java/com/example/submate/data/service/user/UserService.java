package com.example.submate.data.service.user;

import com.example.submate.data.dto.user.UserMeResponse;
import com.example.submate.domain.repository.ResultCallback;

public interface UserService {
    void getMyInfo(ResultCallback<UserMeResponse> callback);

    void updateNickname(String nickname, ResultCallback<Void> callback);

    void deleteMyAccount(ResultCallback<Void> callback);
}
