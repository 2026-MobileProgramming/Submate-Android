package com.example.submate.presentation.report.view;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.example.submate.R;
import com.google.android.material.textview.MaterialTextView;

import java.util.Locale;

final class ExpenseChartPopup {
    private ExpenseChartPopup() {
    }

    static void show(
            Context context,
            View anchor,
            long expense
    ) {

        TextView popupText = new MaterialTextView(context);

        popupText.setText(
                String.format(Locale.KOREA, "%,d", expense)
        );

        popupText.setTextColor(Color.WHITE);
        popupText.setTextAppearance(R.style.ReportText_Body4);
        popupText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        popupText.setGravity(Gravity.CENTER);
        popupText.setPadding(
                dpToPx(context, 10),
                dpToPx(context, 5),
                dpToPx(context, 10),
                dpToPx(context, 5)
        );

        // 팝업 배경 둥글게
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.rgb(45, 45, 50));
        background.setCornerRadius(dpToPx(context, 10));

        popupText.setBackground(background);

        PopupWindow popupWindow = new PopupWindow(
                popupText,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                false
        );

        popupWindow.setOutsideTouchable(true);
        popupWindow.setBackgroundDrawable(
                new GradientDrawable()
        );

        // 팝업 크기 측정
        popupText.measure(
                View.MeasureSpec.makeMeasureSpec(
                        0, View.MeasureSpec.UNSPECIFIED
                ),
                View.MeasureSpec.makeMeasureSpec(
                        0, View.MeasureSpec.UNSPECIFIED
                )
        );

        // 팝업을 막대의 정중앙에 맞춰 표시
        popupWindow.showAsDropDown(
                anchor,
                (anchor.getWidth() - popupText.getMeasuredWidth()) / 2,
                -anchor.getHeight() - dpToPx(context, 48)
        );

        // 약 1.5초 후 자동으로 닫기
        popupText.postDelayed(() -> {
            if (popupWindow.isShowing()) {
                popupWindow.dismiss();
            }
        }, 1500);
    }

    // dp를 px로 변환
    private static int dpToPx(Context context, float dp) {
        return (int) (
                dp * context.getResources()
                        .getDisplayMetrics().density + 0.5f
        );
    }
}
