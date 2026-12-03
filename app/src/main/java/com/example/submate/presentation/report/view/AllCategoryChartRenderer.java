package com.example.submate.presentation.report.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.res.ResourcesCompat;

import com.example.submate.R;
import com.example.submate.domain.model.SubscribeCategory;
import com.google.android.material.textview.MaterialTextView;
import com.example.submate.presentation.report.ReportCategoryColors;
import com.example.submate.presentation.report.model.AllExpenseData;

import java.util.List;
import java.util.Locale;

public class AllCategoryChartRenderer {

    public static void render(
            Context context,
            LinearLayout categoryBar,
            LinearLayout categoryListLayout,
            List<AllExpenseData.CategoryExpense> categoryList,
            long totalExpense
    ) {

        categoryBar.removeAllViews();
        categoryListLayout.removeAllViews();

        if (totalExpense <= 0) {
            return;
        }

        for (int i = 0; i < categoryList.size(); i++) {

            AllExpenseData.CategoryExpense item = categoryList.get(i);

            long amount = item.getAmount();

            if (amount <= 0) {
                continue;
            }

            Integer ratio = item.getRatio();
            long percent = ratio != null ? ratio : Math.round(amount * 100.0 / totalExpense);

            // 1. 위쪽 비율 막대
            View segment = new View(context);

            segment.setBackgroundResource(R.drawable.bg_report_category_bar_segment);
            segment.setBackgroundTintList(ColorStateList.valueOf(
                    ReportCategoryColors.getColor(context, item.getCategory())));

            LinearLayout.LayoutParams segmentParams =
                    new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            amount
                    );

            if (categoryBar.getChildCount() > 0) {
                segmentParams.setMarginStart(dpToPx(context, 4));
            }

            categoryBar.addView(segment, segmentParams);

            // 2. 카테고리별 목록 한 줄
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dpToPx(context, 38));

            LinearLayout.LayoutParams rowParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            if (categoryListLayout.getChildCount() > 0) {
                rowParams.topMargin = dpToPx(context, 4);
            }
            row.setLayoutParams(rowParams);

            // 카테고리 색상 표시
            boolean isFood = item.getCategory() == SubscribeCategory.FOOD;
            String categoryName = isFood ? "음식" : item.getCategoryName();
            TextView categoryBadge = new MaterialTextView(context);
            String badgeText = isFood ? "음" : categoryName;
            if (item.getCategory() == SubscribeCategory.OTT) {
                badgeText = "O";
            } else if (item.getCategory() == SubscribeCategory.AI) {
                badgeText = "A";
            }
            categoryBadge.setText(badgeText);
            categoryBadge.setTextAppearance(R.style.ReportText_Caption);
            categoryBadge.setTypeface(ResourcesCompat.getFont(context, R.font.pretendard_bold));
            categoryBadge.setTextColor(Color.WHITE);
            categoryBadge.setGravity(Gravity.CENTER);

            GradientDrawable badgeBackground = new GradientDrawable();
            badgeBackground.setColor(
                    ReportCategoryColors.getColor(context, item.getCategory())
            );
            badgeBackground.setCornerRadius(dpToPx(context, 8));

            categoryBadge.setBackground(badgeBackground);

            LinearLayout.LayoutParams badgeParams =
                    new LinearLayout.LayoutParams(
                            dpToPx(context, 38),
                            dpToPx(context, 34)
                    );

            row.addView(categoryBadge, badgeParams);

            // 카테고리 이름
            TextView nameText = new MaterialTextView(context);
            nameText.setText(categoryName);
            nameText.setTextAppearance(R.style.ReportText_Body4);
            nameText.setTextColor(
                    context.getResources().getColor(R.color.appblack)
            );

            LinearLayout.LayoutParams nameParams =
                    new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            1
                    );

            nameParams.setMarginStart(dpToPx(context, 12));
            row.addView(nameText, nameParams);

            // 지출 비율
            TextView percentText = new MaterialTextView(context);
            percentText.setText(percent + "%");
            percentText.setTextAppearance(R.style.ReportText_Caption);
            percentText.setTextColor(
                    context.getResources().getColor(R.color.gray500)
            );
            percentText.setGravity(Gravity.END);
            percentText.setMinWidth(dpToPx(context, 32));

            LinearLayout.LayoutParams percentParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            percentParams.setMarginStart(dpToPx(context, 8));
            row.addView(percentText, percentParams);

            // 지출 금액
            TextView amountText = new MaterialTextView(context);
            amountText.setText(
                    String.format(Locale.KOREA, "₩%,d", amount)
            );
            amountText.setTextAppearance(R.style.ReportText_Body4);
            amountText.setTextColor(
                    context.getResources().getColor(R.color.appblack)
            );
            amountText.setGravity(Gravity.END);
            amountText.setMinWidth(dpToPx(context, 75));

            LinearLayout.LayoutParams amountParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            amountParams.setMarginStart(dpToPx(context, 12));
            row.addView(amountText, amountParams);

            categoryListLayout.addView(row);
        }
    }

    private static int dpToPx(Context context, float dp) {
        return (int) (
                dp * context.getResources().getDisplayMetrics().density + 0.5f
        );
    }
}
