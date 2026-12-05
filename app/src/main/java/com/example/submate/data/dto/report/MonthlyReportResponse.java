package com.example.submate.data.dto.report;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

public final class MonthlyReportResponse {
    @SerializedName("year")
    public int year;
    @SerializedName("month")
    public int month;
    @SerializedName("totalAmountKrw")
    public long totalAmountKrw;
    @SerializedName("previousMonthDiffKrw")
    public Long previousMonthDiffKrw;
    @SerializedName("services")
    private List<Service> services;
    @SerializedName("categories")
    private List<ReportCategoryResponse> categories;

    public List<Service> getServices() {
        return services == null ? Collections.emptyList() : services;
    }

    public List<ReportCategoryResponse> getCategories() {
        return categories == null ? Collections.emptyList() : categories;
    }

    public static final class Service {
        @SerializedName("serviceName")
        public String serviceName;
        @SerializedName("category")
        public String category;
        @SerializedName("amountKrw")
        public long amountKrw;
    }
}
