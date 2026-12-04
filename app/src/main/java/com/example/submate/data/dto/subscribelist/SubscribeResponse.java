package com.example.submate.data.dto.subscribelist;

import com.google.gson.annotations.SerializedName;

/** 서버가 내려주는 구독 정보 */
public class SubscribeResponse {
    @SerializedName("id")
    public long id;
    @SerializedName("category")
    public String category;
    @SerializedName("serviceName")
    public String serviceName;
    @SerializedName("status")
    public String status;
    @SerializedName("billingCycle")
    public String billingCycle;
    @SerializedName("paymentMonth")
    public int paymentMonth;
    @SerializedName("paymentDay")
    public int paymentDay;
    @SerializedName("currency")
    public String currency;
    @SerializedName("amount")
    public double amount;
    @SerializedName("memo")
    public String memo;
    /** 서비스명과 같은 이름의 설치된 앱 패키지명. 없으면 "" (리포트 사용량 조회용) */
    @SerializedName("packageName")
    public String packageName;
    // 아래 날짜는 모두 값이 없으면 null입니다. (날짜: yyyy-MM-dd, 시각: ISO-8601)
    @SerializedName("startDate")
    public String startDate;
    @SerializedName("nextPaymentDate")
    public String nextPaymentDate;
    /** 무료 체험 종료일. 값이 있으면 무료 체험 구독입니다. */
    @SerializedName("trialEndDate")
    public String trialEndDate;
    @SerializedName("cancelDate")
    public String cancelDate;
    @SerializedName("createdAt")
    public String createdAt;
    @SerializedName("updatedAt")
    public String updatedAt;
}
