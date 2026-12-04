package com.example.submate.data.repository.user;

import com.example.submate.data.dto.user.UserMeResponse;
import com.example.submate.data.service.user.UserService;
import com.example.submate.domain.repository.ResultCallback;
import com.example.submate.domain.repository.UserRepository;

import javax.inject.Inject;

public class UserRepositoryImpl implements UserRepository {
    private final UserService userService;

    @Inject
    public UserRepositoryImpl(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void getMyInfo(ResultCallback<UserMeResponse> callback) {
        userService.getMyInfo(callback);
    }

    @Override
    public void updateNickname(String nickname, ResultCallback<Void> callback) {
        userService.updateNickname(nickname, callback);
    }

    @Override
    public void deleteMyAccount(ResultCallback<Void> callback) {
        userService.deleteMyAccount(callback);
    }
}
