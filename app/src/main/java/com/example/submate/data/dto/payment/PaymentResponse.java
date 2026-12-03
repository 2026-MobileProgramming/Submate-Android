package com.example.submate.data.dto.payment;

import com.google.gson.annotations.SerializedName;

/**
 * 결제 내역 한 건 (GET payments)
 * 금액과 환율은 결제 당시 값이고, 서비스명과 카테고리는 구독의 현재 값으로.
 */
public class PaymentResponse {
    @SerializedName("id")
    public long id;
    @SerializedName("subscriptionId")
    public long subscriptionId;
    @SerializedName("serviceName")
    public String serviceName;
    @SerializedName("category")
    public String category;
    /** 결제일 (yyyy-MM-dd) */
    @SerializedName("paidDate")
    public String paidDate;
    @SerializedName("billingCycle")
    public String billingCycle;
    @SerializedName("currency")
    public String currency;
    @SerializedName("amount")
    public double amount;
    @SerializedName("exchangeRate")
    public double exchangeRate;
    /** 원화 환산 금액 (외화는 100원 단위 반올림) */
    @SerializedName("amountKrw")
    public long amountKrw;
}
