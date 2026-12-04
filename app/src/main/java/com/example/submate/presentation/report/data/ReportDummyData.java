package com.example.submate.presentation.report.data;

import android.content.Context;

import com.example.submate.domain.model.SubscribeCategory;
import com.example.submate.presentation.report.ReportCategoryColors;
import com.example.submate.presentation.report.model.UsageReportItem;
import com.example.submate.presentation.report.model.ExpenseReportItem;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class ReportDummyData {


    // 월별 사용량 임시 데이터
    public static List<UsageReportItem> getUsageReportData(
            Context context,
            int year,
            int month
    ) {
        List<UsageReportItem> usageList = new ArrayList<>();

        // 현재는 2026년 데이터만 준비
        if (year != 2026) {
            return usageList;
        }

        // 11월 사용량 데이터
        if (month == 11) {

            usageList.add(new UsageReportItem(
                    "넷플릭스",
                    "넷",
                    TimeUnit.HOURS.toMillis(18),
                    100,
                    ReportCategoryColors.getColor(context, SubscribeCategory.OTT),
                    ReportCategoryColors.getColor(context, SubscribeCategory.OTT)
            ));

            usageList.add(new UsageReportItem(
                    "Gemini",
                    "G",
                    TimeUnit.HOURS.toMillis(7),
                    39,
                    ReportCategoryColors.getColor(context, SubscribeCategory.AI),
                    ReportCategoryColors.getColor(context, SubscribeCategory.AI)
            ));

            usageList.add(new UsageReportItem(
                    "라프텔",
                    "라",
                    TimeUnit.HOURS.toMillis(1),
                    6,
                    ReportCategoryColors.getColor(context, SubscribeCategory.OTT),
                    ReportCategoryColors.getColor(context, SubscribeCategory.OTT)
            ));

        }

        // 10월 사용량 데이터
        else if (month == 10) {

            usageList.add(new UsageReportItem(
                    "넷플릭스",
                    "넷",
                    TimeUnit.HOURS.toMillis(12),
                    100,
                    ReportCategoryColors.getColor(context, SubscribeCategory.OTT),
                    ReportCategoryColors.getColor(context, SubscribeCategory.OTT)
            ));

            usageList.add(new UsageReportItem(
                    "Gemini",
                    "G",
                    TimeUnit.HOURS.toMillis(5),
                    42,
                    ReportCategoryColors.getColor(context, SubscribeCategory.AI),
                    ReportCategoryColors.getColor(context, SubscribeCategory.AI)
            ));

            usageList.add(new UsageReportItem(
                    "라프텔",
                    "라",
                    TimeUnit.HOURS.toMillis(4),
                    33,
                    ReportCategoryColors.getColor(context, SubscribeCategory.OTT),
                    ReportCategoryColors.getColor(context, SubscribeCategory.OTT)
            ));
        }

        // 그 외 월은 빈 목록 반환
        return usageList;
    }



    // 월별 지출 임시 데이터
    public static List<ExpenseReportItem> getExpenseReportData(Context context) {

        List<ExpenseReportItem> expenseList = new ArrayList<>();

        expenseList.add(new ExpenseReportItem(
                "Claude",
                "C",
                5000,
                100,
                ReportCategoryColors.getColor(context, SubscribeCategory.AI),
                ReportCategoryColors.getColor(context, SubscribeCategory.AI)
        ));

        expenseList.add(new ExpenseReportItem(
                "Gemini",
                "G",
                4881,
                98,
                ReportCategoryColors.getColor(context, SubscribeCategory.AI),
                ReportCategoryColors.getColor(context, SubscribeCategory.AI)
        ));

        expenseList.add(new ExpenseReportItem(
                "넷플릭스",
                "넷",
                4269,
                85,
                ReportCategoryColors.getColor(context, SubscribeCategory.OTT),
                ReportCategoryColors.getColor(context, SubscribeCategory.OTT)
        ));

        expenseList.add(new ExpenseReportItem(
                "라프텔",
                "라",
                3725,
                75,
                ReportCategoryColors.getColor(context, SubscribeCategory.OTT),
                ReportCategoryColors.getColor(context, SubscribeCategory.OTT)
        ));

        expenseList.add(new ExpenseReportItem(
                "배달의민족",
                "배",
                1500,
                30,
                ReportCategoryColors.getColor(context, SubscribeCategory.FOOD),
                ReportCategoryColors.getColor(context, SubscribeCategory.FOOD)
        ));

        return expenseList;
    }

}
