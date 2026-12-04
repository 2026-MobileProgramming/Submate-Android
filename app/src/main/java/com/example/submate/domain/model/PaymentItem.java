package com.example.submate.domain.model;

/**
 * 실제로 결제된 내역 한 건. (서버 PAYMENTS 기록)
 * amountKrw는 결제 당시 환율로 계산된 금액이라 구독료나 환율이 바뀌어도 그대로.
 */
public final class PaymentItem {
    private final long subscriptionId;
    private final String serviceName;
    private final SubscribeCategory category;
    private final BillingCycle billingCycle;
    private final String paidDate;
    private final SubscribeCurrency currency;
    private final double amount;
    private final long amountKrw;

    public PaymentItem(long subscriptionId, String serviceName, SubscribeCategory category,
                       BillingCycle billingCycle, String paidDate, SubscribeCurrency currency,
                       double amount, long amountKrw) {
        this.subscriptionId = subscriptionId;
        this.serviceName = serviceName == null ? "" : serviceName;
        this.category = category;
        this.billingCycle = billingCycle;
        this.paidDate = paidDate;
        this.currency = currency;
        this.amount = amount;
        this.amountKrw = amountKrw;
    }

    public long getSubscriptionId() {
        return subscriptionId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public SubscribeCategory getCategory() {
        return category;
    }

    public BillingCycle getBillingCycle() {
        return billingCycle;
    }

    /** 결제일 (yyyy-MM-dd) */
    public String getPaidDate() {
        return paidDate;
    }

    /** 결제 당시 통화 */
    public SubscribeCurrency getCurrency() {
        return currency;
    }

    /** 결제 당시 금액 (원래 통화 기준) */
    public double getAmount() {
        return amount;
    }

    public long getAmountKrw() {
        return amountKrw;
    }
}