package com.example.submate.data.dto.report;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

public final class YearlyReportResponse {
    @SerializedName("year")
    public int year;
    @SerializedName("totalAmountKrw")
    public long totalAmountKrw;
    @SerializedName("monthlyAverageKrw")
    public long monthlyAverageKrw;
    @SerializedName("months")
    private List<Month> months;
    @SerializedName("categories")
    private List<ReportCategoryResponse> categories;

    public List<Month> getMonths() {
        return months == null ? Collections.emptyList() : months;
    }

    public List<ReportCategoryResponse> getCategories() {
        return categories == null ? Collections.emptyList() : categories;
    }

    public static final class Month {
        @SerializedName("month")
        public int month;
        @SerializedName("amountKrw")
        public long amountKrw;
        @SerializedName("future")
        public boolean future;
        @SerializedName("categories")
        private List<ReportCategoryResponse> categories;

        public List<ReportCategoryResponse> getCategories() {
            return categories == null ? Collections.emptyList() : categories;
        }
    }
}
