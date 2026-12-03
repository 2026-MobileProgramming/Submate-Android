package com.example.submate.data.dto.report;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

public final class AllReportResponse {
    @SerializedName("startMonth")
    private String startMonth;
    @SerializedName("totalAmountKrw")
    private long totalAmountKrw;
    @SerializedName("subscriptionCount")
    private int subscriptionCount;
    @SerializedName("years")
    private List<Year> years;
    @SerializedName("categories")
    private List<Category> categories;

    public String getStartMonth() {
        return startMonth;
    }

    public long getTotalAmountKrw() {
        return totalAmountKrw;
    }

    public int getSubscriptionCount() {
        return subscriptionCount;
    }

    public List<Year> getYears() {
        return years == null ? Collections.emptyList() : years;
    }

    public List<Category> getCategories() {
        return categories == null ? Collections.emptyList() : categories;
    }

    public static final class Year {
        @SerializedName("year")
        public int year;
        @SerializedName("amountKrw")
        public long amountKrw;
        @SerializedName("expectedAmountKrw")
        public Long expectedAmountKrw;
    }

    public static final class Category {
        @SerializedName("category")
        public String category;
        @SerializedName("amountKrw")
        public long amountKrw;
        @SerializedName("ratio")
        public Integer ratio;
    }
}
