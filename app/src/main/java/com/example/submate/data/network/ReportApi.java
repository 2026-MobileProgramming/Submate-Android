package com.example.submate.data.network;

import com.example.submate.data.dto.report.AllReportResponse;
import retrofit2.Call;
import retrofit2.http.GET;

public interface ReportApi {
    @GET("reports/all")
    Call<AllReportResponse> getAllReport();
}
