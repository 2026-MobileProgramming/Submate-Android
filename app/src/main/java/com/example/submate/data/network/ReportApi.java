package com.example.submate.data.network;

import com.example.submate.data.dto.report.AllReportResponse;
import com.example.submate.data.dto.report.MonthlyReportResponse;
import com.example.submate.data.dto.report.YearlyReportResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ReportApi {
    @GET("reports/monthly")
    Call<MonthlyReportResponse> getMonthlyReport(@Query("year") int year, @Query("month") int month);

    @GET("reports/yearly")
    Call<YearlyReportResponse> getYearlyReport(@Query("year") int year);

    @GET("reports/all")
    Call<AllReportResponse> getAllReport();
}
