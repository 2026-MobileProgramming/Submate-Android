
package com.example.submate.presentation.report.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.widget.TextViewCompat;

import com.example.submate.R;
import com.google.android.material.textview.MaterialTextView;
import com.example.submate.domain.model.SubscribeCategory;
import com.example.submate.presentation.report.ReportCategoryColors;
import com.example.submate.presentation.report.model.AnnualExpenseData;

import java.util.List;

public class AnnualMonthlyChartRenderer {

    public static void render(
            Context context,
            LinearLayout chartLayout,
            List<AnnualExpenseData.MonthlyExpense> monthlyList
    ) {

        chartLayout.removeAllViews();

        if (monthlyList == null || monthlyList.isEmpty()) {
            return;
        }

        // 그래프에서 가장 큰 월 지출 금액 찾기
        long maxExpense = 1;

        for (AnnualExpenseData.MonthlyExpense item : monthlyList) {
            if (!item.isFuture()) {
                maxExpense = Math.max(maxExpense, item.getTotalExpense());
            }
        }

        ColorStateList monthLabelColors = new ColorStateList(
                new int[][]{{android.R.attr.state_selected}, {}},
                new int[]{context.getColor(R.color.pastel_red), context.getColor(R.color.gray500)}
        );
        TextView[] selectedMonthLabel = new TextView[1];

        // 월별 막대 생성
        for (AnnualExpenseData.MonthlyExpense item : monthlyList) {

            LinearLayout monthColumn = new LinearLayout(context);
            monthColumn.setOrientation(LinearLayout.VERTICAL);
            monthColumn.setGravity(
                    Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
            );

            LinearLayout.LayoutParams columnParams =
                    new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            1
                    );

            monthColumn.setLayoutParams(columnParams);

            // 월별 막대 전체 영역
            LinearLayout bar = new LinearLayout(context);
            bar.setOrientation(LinearLayout.VERTICAL);
            bar.setGravity(Gravity.BOTTOM);

            LinearLayout.LayoutParams barParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            0,
                            1
                    );

            barParams.setMarginStart(dpToPx(context, 5));
            barParams.setMarginEnd(dpToPx(context, 5));
            bar.setLayoutParams(barParams);

            TextView monthLabel = new MaterialTextView(context);
            long total = item.getTotalExpense();

            if (total > 0 && !item.isFuture()) {

                int barHeight = Math.max(
                        dpToPx(context, 10),
                        (int) (
                                dpToPx(context, 110)
                                        * total / (float) maxExpense
                        )
                );

                // 전체 막대 높이
                LinearLayout stack = new LinearLayout(context);
                stack.setOrientation(LinearLayout.VERTICAL);
                stack.setGravity(Gravity.BOTTOM);

                LinearLayout.LayoutParams stackParams =
                        new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                barHeight
                        );

                stack.setLayoutParams(stackParams);

                // 막대 전체 모서리 둥글게
                GradientDrawable stackBackground = new GradientDrawable();
                stackBackground.setColor(Color.TRANSPARENT);
                stackBackground.setCornerRadius(dpToPx(context, 10));

                stack.setBackground(stackBackground);
                stack.setClipToOutline(true);

                double categoryTotal = 0;
                for (SubscribeCategory category : SubscribeCategory.values()) {
                    categoryTotal += item.getExpense(category);
                }
                if (categoryTotal > 0) {
                    for (SubscribeCategory category : SubscribeCategory.values()) {
                        addChartSegment(context, stack, item.getExpense(category), categoryTotal,
                                ReportCategoryColors.getColor(context, category));
                    }
                } else {
                    addChartSegment(context, stack, total, total, context.getColor(R.color.gray500));
                }

                bar.addView(stack);

                // 막대를 누르면 해당 월의 지출 금액 표시
                stack.setOnClickListener(v -> {
                    if (selectedMonthLabel[0] != null) {
                        selectedMonthLabel[0].setSelected(false);
                    }
                    monthLabel.setSelected(true);
                    selectedMonthLabel[0] = monthLabel;

                    ExpenseChartPopup.show(
                            context,
                            stack,
                            item.getTotalExpense()
                    );
                });
            }

            monthColumn.addView(bar);

            // 월 표시
            monthLabel.setText(String.valueOf(item.getMonth()));
            monthLabel.setTextAppearance(R.style.ReportText_Caption);
            monthLabel.setTextColor(monthLabelColors);
            monthLabel.setGravity(Gravity.CENTER);
            monthLabel.setMaxLines(1);
            TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                    monthLabel, 8, 12, 1, TypedValue.COMPLEX_UNIT_SP
            );

            LinearLayout.LayoutParams labelParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            dpToPx(context, 20)
                    );

            labelParams.topMargin = dpToPx(context, 6);
            monthLabel.setLayoutParams(labelParams);

            monthColumn.addView(monthLabel);

            chartLayout.addView(monthColumn);
        }
    }

    // 카테고리별 막대 조각 생성
    private static void addChartSegment(
            Context context,
            LinearLayout stack,
            long amount,
            double total,
            int color
    ) {

        if (amount <= 0) return;

        int height = Math.max(
                1,
                (int) (
                        amount / total
                                * stack.getLayoutParams().height
                )
        );

        View segment = new View(context);

        GradientDrawable segmentBackground = new GradientDrawable();
        segmentBackground.setColor(color);
        segmentBackground.setCornerRadius(0);

        segment.setBackground(segmentBackground);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        height
                );

        segment.setLayoutParams(params);

        stack.addView(segment);
    }

    private static int dpToPx(Context context, float dp) {
        return (int) (
                dp * context.getResources()
                        .getDisplayMetrics().density + 0.5f
        );
    }
}
