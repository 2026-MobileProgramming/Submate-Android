package com.example.submate.presentation.report.view;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.Layout;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Space;
import android.widget.TextView;

import androidx.core.content.res.ResourcesCompat;

import com.example.submate.R;
import com.google.android.material.textview.MaterialTextView;
import com.example.submate.presentation.report.ReportCategoryColors;
import com.example.submate.presentation.report.model.AnnualExpenseData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AnnualCategoryLegendRenderer {

    public static void render(
            Context context,
            LinearLayout legendLayout,
            List<AnnualExpenseData.CategoryExpense> categoryList,
            long totalExpense
    ) {
        // 기존 목록 초기화
        legendLayout.removeAllViews();
        List<TextView> amountViews = new ArrayList<>(categoryList.size());
        int amountColumnWidth = 0;

        // 카테고리별 목록 생성
        for (int i = 0; i < categoryList.size(); i++) {

            AnnualExpenseData.CategoryExpense item =
                    categoryList.get(i);

            long amount = item.getAmount();

            long percent = item.getRatio() != null
                    ? item.getRatio()
                    : totalExpense > 0 ? Math.round(amount * 100.0 / totalExpense) : 0;

            // 한 줄을 구성하는 레이아웃
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dpToPx(context, 20));

            LinearLayout.LayoutParams rowParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            rowParams.bottomMargin = dpToPx(context, 4);
            row.setLayoutParams(rowParams);

            // 색상 원형 표시
            View colorDot = new View(context);

            GradientDrawable dotBackground = new GradientDrawable();
            dotBackground.setShape(GradientDrawable.OVAL);
            dotBackground.setColor(
                    ReportCategoryColors.getColor(context, item.getCategory())
            );

            colorDot.setBackground(dotBackground);

            LinearLayout.LayoutParams dotParams =
                    new LinearLayout.LayoutParams(
                            dpToPx(context, 7),
                            dpToPx(context, 7)
                    );

            dotParams.setMarginEnd(dpToPx(context, 8));
            row.addView(colorDot, dotParams);

            // 카테고리 이름
            TextView nameText = new MaterialTextView(context);
            nameText.setText(item.getCategoryName());
            nameText.setTextAppearance(R.style.ReportText_Body4);
            nameText.setTextColor(
                    context.getResources().getColor(R.color.appblack)
            );

            LinearLayout.LayoutParams nameParams =
                    new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            2
                    );

            row.addView(nameText, nameParams);

            // 지출 비율
            TextView percentText = new MaterialTextView(context);
            percentText.setText(percent + "%");
            percentText.setTextAppearance(R.style.ReportText_Caption);
            percentText.setGravity(Gravity.CENTER);
            percentText.setTextColor(
                    context.getResources().getColor(R.color.gray500)
            );

            LinearLayout.LayoutParams percentParams =
                    new LinearLayout.LayoutParams(
                            dpToPx(context, 36),
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            row.addView(percentText, percentParams);

            row.addView(new Space(context), new LinearLayout.LayoutParams(0, 0, 1));

            // 지출 금액
            TextView amountText = new MaterialTextView(context);

            amountText.setText(
                    String.format(Locale.KOREA, "₩%,d", amount)
            );

            amountText.setTextAppearance(R.style.ReportText_Caption);
            amountText.setTypeface(ResourcesCompat.getFont(context, R.font.pretendard_bold));
            amountText.setTextColor(
                    context.getResources().getColor(R.color.appblack)
            );
            amountText.setGravity(Gravity.END);
            int amountWidth = (int) Math.ceil(
                    Layout.getDesiredWidth(amountText.getText(), amountText.getPaint())
            ) + amountText.getCompoundPaddingLeft() + amountText.getCompoundPaddingRight();
            amountColumnWidth = Math.max(amountColumnWidth, amountWidth);
            amountViews.add(amountText);

            LinearLayout.LayoutParams amountParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            row.addView(amountText, amountParams);

            // 완성된 한 줄을 목록에 추가
            legendLayout.addView(row);
        }

        for (TextView amountView : amountViews) {
            amountView.setMinWidth(amountColumnWidth);
        }
    }

    // dp를 px로 변환
    private static int dpToPx(Context context, float dp) {
        return (int) (
                dp * context.getResources().getDisplayMetrics().density + 0.5f
        );
    }
}
