package com.example.submate.data.dto.user;

/** GET users/me 응답 */
public class UserMeResponse {
    private Long id;
    private String email;
    private String nickname;
    private String createdAt;
    private int subscribingCount;
    private int freeTrialCount;
    private int cancelScheduledCount;

    public Long getId() { return id; }

    public String getEmail() { return email; }

    public String getNickname() { return nickname; }

    public String getCreatedAt() { return createdAt; }

    public int getSubscribingCount() { return subscribingCount; }

    public int getFreeTrialCount() { return freeTrialCount; }

    public int getCancelScheduledCount() { return cancelScheduledCount; }
}
