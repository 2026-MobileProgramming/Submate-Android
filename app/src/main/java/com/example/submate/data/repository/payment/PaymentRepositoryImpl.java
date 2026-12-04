package com.example.submate.data.repository.payment;

import com.example.submate.data.service.payment.PaymentService;
import com.example.submate.domain.model.PaymentItem;
import com.example.submate.domain.repository.PaymentRepository;
import com.example.submate.domain.repository.ResultCallback;
import java.util.List;
import javax.inject.Inject;

public class PaymentRepositoryImpl implements PaymentRepository {
    private final PaymentService service;

    @Inject
    public PaymentRepositoryImpl(PaymentService service) {
        this.service = service;
    }

    @Override
    public void getPayments(String from, String to, ResultCallback<List<PaymentItem>> callback) {
        service.getPayments(from, to, callback);
    }
}