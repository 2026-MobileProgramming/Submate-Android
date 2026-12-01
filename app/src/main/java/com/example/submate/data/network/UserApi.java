package com.example.submate.data.network;

import com.example.submate.data.dto.user.NicknameUpdateRequest;
import com.example.submate.data.dto.user.UserMeResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;

public interface UserApi {
    @GET("users/me")
    Call<UserMeResponse> getMyInfo();

    @PATCH("users/me")
    Call<Void> updateNickname(@Body NicknameUpdateRequest request);

    @DELETE("users/me")
    Call<Void> deleteMyAccount();
}
