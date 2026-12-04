package com.example.submate.data.service.payment;

import com.example.submate.domain.model.PaymentItem;
import com.example.submate.domain.repository.ResultCallback;
import java.util.List;

/** 결제 내역을 가져오는 외부 데이터 소스(서버)의 경계입니다. */
public interface PaymentService {
    void getPayments(String from, String to, ResultCallback<List<PaymentItem>> callback);
}