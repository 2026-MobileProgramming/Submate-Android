package com.example.submate.presentation.report.view;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.submate.R;
import com.google.android.material.textview.MaterialTextView;
import com.example.submate.presentation.report.model.AllExpenseData;

import java.util.List;

public class AllYearlyChartRenderer {

    private static final int MAX_BAR_HEIGHT_DP = 72;

    public static void render(
            Context context,
            LinearLayout chartLayout,
            List<AllExpenseData.YearlyExpense> yearlyList,
            int currentYear
    ) {

        chartLayout.removeAllViews();

        int firstVisibleYearIndex = Math.max(0, yearlyList.size() - 3);
        List<AllExpenseData.YearlyExpense> visibleYears =
                yearlyList.subList(firstVisibleYearIndex, yearlyList.size());
        long maxExpense = 1;

        for (AllExpenseData.YearlyExpense item : visibleYears) {
            maxExpense = Math.max(maxExpense, item.getAmount());
            if (item.getYear() == currentYear && item.getExpectedAmount() != null) {
                maxExpense = Math.max(maxExpense, item.getExpectedAmount());
            }
        }

        int[] barColors = {
                context.getResources().getColor(R.color.pri200),
                context.getResources().getColor(R.color.pri400),
                context.getResources().getColor(R.color.pri700)
        };

        for (int i = 0; i < visibleYears.size(); i++) {
            AllExpenseData.YearlyExpense item = visibleYears.get(i);
            boolean isCurrentYear = item.getYear() == currentYear;
            String label = String.valueOf(item.getYear());
            int barColor = isCurrentYear ? barColors[2] : barColors[i];
            int labelColor = context.getColor(isCurrentYear ? R.color.pri700 : R.color.gray600);
            addColumn(context, chartLayout, label, item.getAmount(), maxExpense,
                    barColor, labelColor, isCurrentYear,
                    isCurrentYear ? item.getExpectedAmount() : null);
        }
    }

    private static void addColumn(
            Context context,
            LinearLayout chartLayout,
            String label,
            long amount,
            long maxExpense,
            int barColor,
            int labelColor,
            boolean isCurrentYear,
            Long projectedExpense
    ) {

        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

        LinearLayout.LayoutParams columnParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (chartLayout.getChildCount() > 0) {
            columnParams.setMarginStart(dpToPx(context, 14));
        }

        LinearLayout bars = new LinearLayout(context);
        bars.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        bars.setBaselineAligned(false);
        bars.setMinimumHeight(dpToPx(context, MAX_BAR_HEIGHT_DP));
        column.addView(bars, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        View actualBar = createBar(context, label + " 실제 구독료", amount, maxExpense, barColor, false);
        if (projectedExpense != null) {
            int pairedBarWidth = dpToPx(context, 44);
            bars.addView(actualBar, pairedBarWidth, actualBar.getMinimumHeight());

            LinearLayout projection = new LinearLayout(context);
            projection.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams projectionParams =
                    new LinearLayout.LayoutParams(pairedBarWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
            projectionParams.setMarginStart(dpToPx(context, 4));
            bars.addView(projection, projectionParams);

            TextView projectionLabel = new MaterialTextView(context);
            projectionLabel.setText("예상");
            projectionLabel.setTextAppearance(R.style.ReportText_Caption);
            projectionLabel.setTextColor(labelColor);
            projectionLabel.setGravity(Gravity.CENTER);
            projection.addView(projectionLabel, ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);

            View projectedBar = createBar(context, label + " 연간 예상 총액", projectedExpense,
                    maxExpense, barColor, true);
            projection.addView(projectedBar, ViewGroup.LayoutParams.MATCH_PARENT,
                    projectedBar.getMinimumHeight());
        } else {
            bars.addView(actualBar, dpToPx(context, 52), actualBar.getMinimumHeight());
        }

        TextView yearText = new MaterialTextView(context);
        yearText.setText(label);
        yearText.setTextAppearance(isCurrentYear ? R.style.ReportText_Body4 : R.style.ReportText_Caption);
        yearText.setTextColor(labelColor);
        yearText.setGravity(Gravity.CENTER);
        column.addView(yearText, ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(context, 30));
        chartLayout.addView(column, columnParams);
    }

    private static View createBar(Context context, String label, long amount, long maxExpense,
                                  int barColor, boolean projected) {
        int barHeight = Math.max(dpToPx(context, 8),
                Math.round(amount / (float) maxExpense * dpToPx(context, MAX_BAR_HEIGHT_DP)));

        View bar = new View(context);
        bar.setMinimumHeight(barHeight);

        GradientDrawable barBackground = new GradientDrawable();
        barBackground.setColor(projected ? context.getColor(R.color.pri100) : barColor);
        barBackground.setCornerRadius(dpToPx(context, 6));
        if (projected) {
            barBackground.setStroke(dpToPx(context, 1), barColor, dpToPx(context, 4), dpToPx(context, 3));
        }

        bar.setBackground(barBackground);

        // 막대 클릭 시 지출 금액 팝업 표시
        bar.setContentDescription(
                String.format(context.getResources().getConfiguration().getLocales().get(0),
                        "%s, %,d원", label, amount)
        );
        bar.setOnClickListener(v -> ExpenseChartPopup.show(context, bar, amount));

        return bar;
    }

    private static int dpToPx(Context context, float dp) {
        return (int) (
                dp * context.getResources().getDisplayMetrics().density + 0.5f
        );
    }
}
