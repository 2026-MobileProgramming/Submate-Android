package com.example.submate.domain.repository;

import com.example.submate.domain.model.PaymentItem;
import java.util.List;

/** 결제 내역 저장소 (캘린더의 지난 결제 금액용) */
public interface PaymentRepository {
    /** from ~ to (둘 다 포함) 사이의 결제 내역 */
    void getPayments(String from, String to, ResultCallback<List<PaymentItem>> callback);
}