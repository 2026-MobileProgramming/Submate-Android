package com.example.submate.data.network;

import com.example.submate.data.dto.payment.PaymentResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/** 결제 내역 서버 API
 * from ~ to (둘 다 포함) 사이의 결제 내역 */
public interface PaymentApi {
    @GET("payments")
    Call<List<PaymentResponse>> getPayments(@Query("from") String from, @Query("to") String to);
}