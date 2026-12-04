package com.example.submate.data.service.payment;

import androidx.annotation.NonNull;
import com.example.submate.data.dto.payment.PaymentResponse;
import com.example.submate.data.network.PaymentApi;
import com.example.submate.domain.model.BillingCycle;
import com.example.submate.domain.model.PaymentItem;
import com.example.submate.domain.model.SubscribeCategory;
import com.example.submate.domain.model.SubscribeCurrency;
import com.example.submate.domain.repository.ResultCallback;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PaymentServiceImpl implements PaymentService {
    private static final String NETWORK_ERROR = "네트워크 연결을 확인해주세요.";

    private final PaymentApi api;

    @Inject
    public PaymentServiceImpl(PaymentApi api) {
        this.api = api;
    }

    @Override
    public void getPayments(String from, String to, ResultCallback<List<PaymentItem>> callback) {
        api.getPayments(from, to).enqueue(new Callback<List<PaymentResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<PaymentResponse>> call,
                                   @NonNull Response<List<PaymentResponse>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    callback.onError("요청에 실패했습니다. (" + response.code() + ")");
                    return;
                }
                List<PaymentItem> items = new ArrayList<>();
                for (PaymentResponse body : response.body()) {
                    items.add(toItem(body));
                }
                callback.onSuccess(items);
            }

            @Override
            public void onFailure(@NonNull Call<List<PaymentResponse>> call, @NonNull Throwable t) {
                callback.onError(NETWORK_ERROR);
            }
        });
    }

    private static PaymentItem toItem(PaymentResponse response) {
        return new PaymentItem(
                response.subscriptionId,
                response.serviceName,
                parse(SubscribeCategory.class, response.category, SubscribeCategory.ETC),
                parse(BillingCycle.class, response.billingCycle, BillingCycle.MONTHLY),
                response.paidDate,
                parse(SubscribeCurrency.class, response.currency, SubscribeCurrency.KRW),
                response.amount,
                response.amountKrw);
    }

    private static <E extends Enum<E>> E parse(Class<E> type, String value, E defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException e) {
            return defaultValue;
        }
    }
}