package com.example.submate.data.dto.report;

import com.google.gson.annotations.SerializedName;

public final class ReportCategoryResponse {
    @SerializedName("category")
    public String category;
    @SerializedName("amountKrw")
    public long amountKrw;
    @SerializedName("ratio")
    public Integer ratio;
}
