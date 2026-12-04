package com.example.submate.data.service.user;

import com.example.submate.data.dto.user.NicknameUpdateRequest;
import com.example.submate.data.dto.user.UserMeResponse;
import com.example.submate.data.network.UserApi;
import com.example.submate.domain.repository.ResultCallback;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.inject.Inject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserServiceImpl implements UserService {
    private static final String NETWORK_ERROR = "네트워크 연결을 확인해주세요.";

    private final UserApi api;

    @Inject
    public UserServiceImpl(UserApi api) {
        this.api = api;
    }

    @Override
    public void getMyInfo(ResultCallback<UserMeResponse> callback) {
        api.getMyInfo().enqueue(new Callback<UserMeResponse>() {
            @Override
            public void onResponse(Call<UserMeResponse> call, Response<UserMeResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(parseErrorMessage(response.errorBody(), response.code()));
                }
            }

            @Override
            public void onFailure(Call<UserMeResponse> call, Throwable t) {
                callback.onError(NETWORK_ERROR);
            }
        });
    }

    @Override
    public void updateNickname(String nickname, ResultCallback<Void> callback) {
        api.updateNickname(new NicknameUpdateRequest(nickname)).enqueue(voidCallback(callback));
    }

    @Override
    public void deleteMyAccount(ResultCallback<Void> callback) {
        api.deleteMyAccount().enqueue(voidCallback(callback));
    }

    private Callback<Void> voidCallback(ResultCallback<Void> callback) {
        return new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError(parseErrorMessage(response.errorBody(), response.code()));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                callback.onError(NETWORK_ERROR);
            }
        };
    }

    private String parseErrorMessage(ResponseBody errorBody, int httpCode) {
        if (httpCode == 401) {
            return "로그인이 만료되었습니다. 다시 로그인해주세요.";
        }
        try {
            if (errorBody != null) {
                JsonObject json = JsonParser.parseString(errorBody.string()).getAsJsonObject();
                String code = json.has("error") ? json.get("error").getAsString()
                        : (json.has("code") ? json.get("code").getAsString() : "");
                switch (code) {
                    case "INVALID_NICKNAME":
                    case "INVALID_INPUT":
                        return "닉네임은 한글, 영문, 숫자 1~8자만 가능합니다.";
                    case "USER_NOT_FOUND":
                        return "사용자 정보를 찾을 수 없습니다.";
                }
            }
        } catch (Exception ignored) {
        }
        return "요청에 실패했습니다. (" + httpCode + ")";
    }
}
