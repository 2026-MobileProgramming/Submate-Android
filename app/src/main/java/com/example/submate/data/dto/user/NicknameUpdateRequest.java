package com.example.submate.data.dto.user;

/** PATCH users/me 요청 */
public class NicknameUpdateRequest {
    private final String nickname;

    public NicknameUpdateRequest(String nickname) {
        this.nickname = nickname;
    }
}
