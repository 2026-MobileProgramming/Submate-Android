package com.example.submate.presentation.subscribelist.activity;

import android.os.Bundle;
import android.os.Build;
import android.app.Dialog;
import android.content.Intent;
import android.provider.Settings;
import android.view.Window;
import android.view.WindowManager;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.submate.R;
import com.example.submate.core.util.ClipboardUtil;
import com.example.submate.core.util.CommonToast;
import com.example.submate.core.util.UsageStatsUtil;
import com.example.submate.data.dto.user.UserMeResponse;
import com.example.submate.domain.model.NotificationSettings;
import com.example.submate.domain.model.NotificationType;
import com.example.submate.presentation.calendar.fragment.CalendarFragment;
import com.example.submate.presentation.common.dialog.NotificationDialogManager;
import com.example.submate.presentation.common.view.SubmateDialog;
import com.example.submate.presentation.common.view.SubmateToast;
import com.example.submate.presentation.notification.fragment.NotificationFragment;
import com.example.submate.presentation.subscribelist.fragment.SubscribeListFragment;
import com.example.submate.presentation.onboarding.activity.OnboardingActivity;
import com.example.submate.presentation.report.ReportFragment;
import com.example.submate.presentation.setting.viewmodel.NotificationSettingViewModel;
import com.example.submate.presentation.setting.viewmodel.SettingViewModel;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {
    private static final String TAG_SUBSCRIBE_LIST = "subscribe_list";
    private static final String TAG_CALENDAR = "calendar";
    private static final String KEY_SELECTED_TAB = "selected_tab";
    private static final String TAG_REPORT = "report";
    private static final String TAG_NOTIFICATION = "notification";
    private static final int[] TAB_IDS = {
            R.id.navigation_calendar,
            R.id.navigation_subscribe_list,
            R.id.navigation_report,
            R.id.navigation_setting
    };

    private int selectedTabId;
    private Long pendingCalendarEpochDay;
    private SettingViewModel settingViewModel;
    private NotificationSettingViewModel notificationSettingViewModel;
    private NotificationDialogManager notificationDialogManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        notificationDialogManager = new NotificationDialogManager(this, this::setToggleValue);
        settingViewModel = new ViewModelProvider(this).get(SettingViewModel.class);
        settingViewModel.getUserInfo().observe(this, this::bindUserInfo);
        notificationSettingViewModel = new ViewModelProvider(this).get(NotificationSettingViewModel.class);
        notificationSettingViewModel.getSettings().observe(this, this::bindNotificationValues);
        settingViewModel.getAccountDeleted().observe(this, deleted -> {
            if (deleted) {
                CommonToast.show(this, "회원 탈퇴가 완료되었습니다");
                moveToLogin();
            }
        });
        settingViewModel.getErrorMessage().observe(this, message -> {
            if (message != null) {
                SubmateToast.show(this, message);
                settingViewModel.clearErrorMessage();
            }
        });
        for (int tabId : TAB_IDS) {
            findViewById(tabId).setOnClickListener(v -> selectTab(tabId));
        }
        // 화면이 회전되어 다시 만들어져도 보고 있던 탭을 유지합니다.
        selectTab(savedInstanceState == null
                ? R.id.navigation_calendar
                : savedInstanceState.getInt(KEY_SELECTED_TAB, R.id.navigation_calendar));
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_TAB, selectedTabId);
    }

    private void selectTab(int tabId) {
        selectedTabId = tabId;
        for (int id : TAB_IDS) {
            findViewById(id).setSelected(id == tabId);
        }
        if (tabId == R.id.navigation_subscribe_list) {
            showSubscribeList();
        } else if (tabId == R.id.navigation_report) {
            showReport();
        } else if (tabId == R.id.navigation_setting) {
            showScreen(R.layout.screen_setting);
        } else {
            showCalendar();
        }
        if (tabId == R.id.navigation_report && !UsageStatsUtil.hasUsageAccess(this)) {
            showNoAccessScreen();
            showAccessDialog();
        }
    }

    private void showReport() {
        if (getSupportFragmentManager().findFragmentByTag(TAG_REPORT) != null) {
            return;
        }

        removeSubscribeListFragment();

        FrameLayout container = findViewById(R.id.tab_container);
        container.removeAllViews();

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.tab_container, new ReportFragment(), TAG_REPORT)
                .commit();
    }

    /** 아직 Fragment가 없는 탭은 레이아웃만 보여줍니다. */
    private void showScreen(int layoutId) {
        removeSubscribeListFragment();
        removeReportFragment();
        removeCalendarFragment();
        removeNotificationFragment();
        FrameLayout container = findViewById(R.id.tab_container);
        container.removeAllViews();
        LayoutInflater.from(this).inflate(layoutId, container, true);
        if (layoutId == R.layout.screen_setting) {
            bindSettingMenu();
            settingViewModel.loadMyInfo();
        }
    }

    private void bindSettingMenu() {
        findViewById(R.id.setting_account).setOnClickListener(v -> showSettingDetail(R.layout.setting_account, "계정"));
        findViewById(R.id.setting_list).setOnClickListener(v -> showSettingDetail(R.layout.setting_list, "내 구독 현황"));
        findViewById(R.id.setting_notification).setOnClickListener(v -> showSettingDetail(R.layout.setting_notification, "알림 설정"));
        findViewById(R.id.setting_access).setOnClickListener(v -> showSettingDetail(R.layout.setting_access, "앱 내 권한"));
        findViewById(R.id.setting_contact).setOnClickListener(v -> showSettingDetail(R.layout.setting_contact, "문의하기"));
    }

    private void showSettingDetail(int layoutId, String title) {
        FrameLayout container = findViewById(R.id.tab_container);
        container.removeAllViews();
        LayoutInflater.from(this).inflate(layoutId, container, true);
        findViewById(R.id.common_sub_header).setOnClickListener(v -> showSettingMenu());
        ((android.widget.TextView) findViewById(R.id.common_sub_header_title)).setText(title);
        if (layoutId == R.layout.setting_notification) {
            bindNotificationSettings();
        }
        if (layoutId == R.layout.setting_list) {
            bindSubscribeListLink();
            bindUserInfo(settingViewModel.getUserInfo().getValue());
            settingViewModel.loadMyInfo();
        }
        if (layoutId == R.layout.setting_contact) {
            bindContactEmailCopy();
        }
        if (layoutId == R.layout.setting_account) {
            findViewById(R.id.account_edit_nickname).setOnClickListener(v -> showNicknameEdit());
            findViewById(R.id.account_logout).setOnClickListener(v -> showLogoutDialog());
            findViewById(R.id.account_withdraw).setOnClickListener(v -> showWithdrawDialog());
            bindUserInfo(settingViewModel.getUserInfo().getValue());
            settingViewModel.loadMyInfo();
        }
        if (layoutId == R.layout.setting_access) {
            bindUsageAccess();
        }
    }

    private void showLogoutDialog() {
        new SubmateDialog(this)
                .setMessage("로그아웃 하시겠습니까?")
                .setNegativeButton("취소", null)
                .setPositiveButton("확인", this::logout)
                .show();
    }

    private void showWithdrawDialog() {
        new SubmateDialog(this)
                .setMessage("정말 탈퇴하시겠습니까?")
                .setWarning("탈퇴하면 모든 정보가 삭제됩니다.")
                .setNegativeButton("취소", null)
                .setPositiveButton("탈퇴", settingViewModel::deleteAccount)
                .show();
    }

    private void logout() {
        settingViewModel.logout();
        moveToLogin();
    }

    /** 로그아웃·탈퇴 후 뒤로가기로 돌아올 수 없도록 열려 있던 화면을 모두 닫고 로그인 화면으로 이동합니다. */
    private void moveToLogin() {
        Intent intent = new Intent(this, OnboardingActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void bindUsageAccess() {
        TextView button = findViewById(R.id.access_permission_button);
        button.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
        updateUsageAccessButton(button);
    }

    private void showAccessDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.access_modal);
        dialog.setCanceledOnTouchOutside(true);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
            WindowManager.LayoutParams params = window.getAttributes();
            params.dimAmount = 0.35f;
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setAttributes(params);
        }
        dialog.findViewById(R.id.access_modal_close).setOnClickListener(v -> {
            dialog.dismiss();
            if (!UsageStatsUtil.hasUsageAccess(this)) {
                showNoAccessScreen();
            }
        });
        dialog.findViewById(R.id.access_modal_open_settings).setOnClickListener(v -> {
            startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
            dialog.dismiss();
        });
        dialog.show();
        if (window != null) window.setLayout(dp(350), dp(340));
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void showNoAccessScreen() {
        FrameLayout container = findViewById(R.id.tab_container);
        container.removeAllViews();
        LayoutInflater.from(this).inflate(R.layout.no_access, container, true);
    }

    private void updateUsageAccessButton(TextView button) {
        boolean hasAccess = UsageStatsUtil.hasUsageAccess(this);
        button.setText(hasAccess ? "접근 권한 허용됨" : "접근 허용하러 가기");
        button.setBackgroundResource(hasAccess
                ? R.drawable.bg_access_permission_granted
                : R.drawable.bg_access_permission_button);
    }

    @Override
    protected void onResume() {
        super.onResume();
        TextView button = findViewById(R.id.access_permission_button);
        if (button != null) updateUsageAccessButton(button);
        if (selectedTabId == R.id.navigation_report && UsageStatsUtil.hasUsageAccess(this)) {
            showScreen(R.layout.screen_report);
        }
    }

    private void showNicknameEdit() {
        FrameLayout container = findViewById(R.id.tab_container);
        container.removeAllViews();
        LayoutInflater.from(this).inflate(R.layout.setting_acount_nickname, container, true);
        findViewById(R.id.common_sub_header).setOnClickListener(v -> showSettingDetail(R.layout.setting_account, "계정"));
        ((android.widget.TextView) findViewById(R.id.common_sub_header_title)).setText("계정");
        String currentNickname = getCurrentNickname();
        ((android.widget.EditText) findViewById(R.id.nickname_edit)).setText(currentNickname);
        ((android.widget.EditText) findViewById(R.id.nickname_edit)).setSelection(currentNickname.length());
        bindUserInfo(settingViewModel.getUserInfo().getValue());
        findViewById(R.id.nickname_display).setOnClickListener(v -> beginNicknameEdit());
        findViewById(R.id.nickname_edit_icon).setOnClickListener(v -> beginNicknameEdit());
        View.OnClickListener returnToAccount = v -> showSettingDetail(R.layout.setting_account, "계정");
        findViewById(R.id.nickname_cancel).setOnClickListener(returnToAccount);
        findViewById(R.id.nickname_save).setOnClickListener(v -> {
            android.widget.EditText nicknameEdit = findViewById(R.id.nickname_edit);
            String nickname = nicknameEdit.getText().toString().trim();
            if (nickname.equals(getCurrentNickname())) {
                showSettingDetail(R.layout.setting_account, "계정");
                return;
            }
            settingViewModel.updateNickname(nickname, () -> {
                // 저장 중에 다른 화면으로 이동했다면 화면을 바꾸지 않습니다.
                if (findViewById(R.id.nickname_save) != null) {
                    SubmateToast.show(this, "닉네임이 변경되었습니다");
                    showSettingDetail(R.layout.setting_account, "계정");
                }
            });
        });
    }

    private String getCurrentNickname() {
        UserMeResponse user = settingViewModel.getUserInfo().getValue();
        return user != null && user.getNickname() != null ? user.getNickname() : "";
    }

    /** 현재 보이는 설정 화면에 GET users/me 결과를 채웁니다. */
    private void bindUserInfo(UserMeResponse user) {
        if (user == null) {
            return;
        }
        setTextIfVisible(R.id.account_nickname, user.getNickname() + " 님");
        setTextIfVisible(R.id.account_email, user.getEmail());
        setTextIfVisible(R.id.nickname_email, user.getEmail());
        setTextIfVisible(R.id.setting_subscribing_count, String.valueOf(user.getSubscribingCount()));
        setTextIfVisible(R.id.setting_free_trial_count, String.valueOf(user.getFreeTrialCount()));
        setTextIfVisible(R.id.setting_cancel_scheduled_count, String.valueOf(user.getCancelScheduledCount()));
        View nicknameEdit = findViewById(R.id.nickname_edit);
        // 닉네임을 입력하는 중에는 표시용 닉네임을 덮어쓰지 않습니다.
        if (nicknameEdit == null || nicknameEdit.getVisibility() != View.VISIBLE) {
            setTextIfVisible(R.id.nickname_display, user.getNickname() + " 님");
        }
    }

    private void setTextIfVisible(int viewId, String text) {
        TextView view = findViewById(viewId);
        if (view != null) {
            view.setText(text);
        }
    }

    private void beginNicknameEdit() {
        findViewById(R.id.nickname_display).setVisibility(View.GONE);
        findViewById(R.id.nickname_edit).setVisibility(View.VISIBLE);
        findViewById(R.id.nickname_edit_icon).setVisibility(View.GONE);
        findViewById(R.id.nickname_edit).requestFocus();
    }

    private void bindContactEmailCopy() {
        findViewById(R.id.contact_copy_email).setOnClickListener(v -> {
            ClipboardUtil.copy(this, "문의 이메일", "submate.team@gmail.com");
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                SubmateToast.show(this, "이메일이 복사되었습니다");
            }
        });
    }

    private void showSettingMenu() {
        FrameLayout container = findViewById(R.id.tab_container);
        container.removeAllViews();
        LayoutInflater.from(this).inflate(R.layout.screen_setting, container, true);
        bindSettingMenu();
    }

    /** 헤더의 알림 버튼을 누르면 알림 화면을 보여줍니다. */
    public void openNotifications() {
        removeSubscribeListFragment();
        removeReportFragment();
        removeCalendarFragment();
        FrameLayout container = findViewById(R.id.tab_container);
        container.removeAllViews();
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.tab_container, new NotificationFragment(), TAG_NOTIFICATION)
                .commit();
    }

    /** 알림 화면에서 뒤로가기를 누르면 알림을 열었던 탭으로 돌아갑니다. */
    public void closeNotifications() {
        selectTab(selectedTabId);
    }

    /** 알림을 누르면 캘린더 탭의 그 알림 날짜(결제일, 체험 종료일)로 이동합니다. */
    public void openCalendar(long epochDay) {
        pendingCalendarEpochDay = epochDay;
        selectTab(R.id.navigation_calendar);
    }

    private void bindSubscribeListLink() {
        android.widget.TextView link = findViewById(R.id.subscribe_list_link);
        String message = "자세한 내용은 구독목록 탭에서 확인하세요!";
        SpannableString spannable = new SpannableString(message);
        int start = message.indexOf("구독목록");
        int end = start + "구독목록".length();
        spannable.setSpan(new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                selectTab(R.id.navigation_subscribe_list);
            }

            @Override
            public void updateDrawState(android.text.TextPaint drawState) {
                drawState.setColor(getColor(R.color.pri700));
                drawState.setUnderlineText(false);
            }

        }, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        link.setText(spannable);
        link.setMovementMethod(LinkMovementMethod.getInstance());
        link.setHighlightColor(android.graphics.Color.TRANSPARENT);
    }

    private void bindNotificationSettings() {
        findViewById(R.id.notification_push).setOnClickListener(v -> notificationDialogManager.showPushDialog());
        findViewById(R.id.notification_payment).setOnClickListener(v -> notificationDialogManager.showCommonNotificationDialog("결제일 알림", R.id.notification_payment_value));
        findViewById(R.id.notification_expiring).setOnClickListener(v -> notificationDialogManager.showCommonNotificationDialog("해지예정 구독 알림", R.id.notification_expiring_value));
        findViewById(R.id.notification_trial).setOnClickListener(v -> notificationDialogManager.showCommonNotificationDialog("무료체험 종료 알림", R.id.notification_trial_value));
        bindNotificationValues(notificationSettingViewModel.getSettings().getValue());
    }

    /** 모달에서 고른 값을 화면에 반영하고 DataStore에 저장합니다. */
    private void setToggleValue(int valueViewId, boolean enabled) {
        showToggleValue(valueViewId, enabled);
        NotificationType type = notificationTypeOf(valueViewId);
        if (type != null) {
            notificationSettingViewModel.setEnabled(type, enabled);
        }
    }

    /** DataStore에 저장된 알림 설정 값을 알림 설정 화면에 채웁니다. */
    private void bindNotificationValues(NotificationSettings settings) {
        if (settings == null || findViewById(R.id.notification_push_value) == null) {
            return;
        }
        showToggleValue(R.id.notification_push_value, settings.isEnabled(NotificationType.PUSH));
        showToggleValue(R.id.notification_payment_value, settings.isEnabled(NotificationType.PAYMENT));
        showToggleValue(R.id.notification_expiring_value, settings.isEnabled(NotificationType.EXPIRING));
        showToggleValue(R.id.notification_trial_value, settings.isEnabled(NotificationType.TRIAL));
    }

    private void showToggleValue(int valueViewId, boolean enabled) {
        TextView valueView = findViewById(valueViewId);
        if (valueView == null) {
            return;
        }
        boolean isPush = valueViewId == R.id.notification_push_value;
        String onText = isPush ? "동의" : "ON";
        String offText = isPush ? "거부" : "OFF";
        valueView.setText(enabled ? onText : offText);
        valueView.setTextColor(getColor(enabled ? R.color.pri800 : R.color.error500));
    }

    private NotificationType notificationTypeOf(int valueViewId) {
        if (valueViewId == R.id.notification_push_value) return NotificationType.PUSH;
        if (valueViewId == R.id.notification_payment_value) return NotificationType.PAYMENT;
        if (valueViewId == R.id.notification_expiring_value) return NotificationType.EXPIRING;
        if (valueViewId == R.id.notification_trial_value) return NotificationType.TRIAL;
        return null;
    }

    /** 구독 목록 탭은 Fragment로 보여줍니다. */
    private void showSubscribeList() {
        removeReportFragment();
        if (getSupportFragmentManager().findFragmentByTag(TAG_SUBSCRIBE_LIST) != null) {
            return;
        }
        FrameLayout container = findViewById(R.id.tab_container);
        container.removeAllViews();
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.tab_container, new SubscribeListFragment(), TAG_SUBSCRIBE_LIST)
                .commit();
    }

    private void removeSubscribeListFragment() {
        Fragment fragment = getSupportFragmentManager().findFragmentByTag(TAG_SUBSCRIBE_LIST);
        if (fragment != null) {
            getSupportFragmentManager().beginTransaction().remove(fragment).commitNow();
        }
    }

    private void removeReportFragment() {
        Fragment fragment = getSupportFragmentManager()
                .findFragmentByTag(TAG_REPORT);

        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .remove(fragment)
                    .commitNow();
        }
    }

    private void showCalendar() {
        if (getSupportFragmentManager().findFragmentByTag(TAG_CALENDAR) != null) {
            return;
        }
        FrameLayout container = findViewById(R.id.tab_container);
        container.removeAllViews();
        CalendarFragment fragment = pendingCalendarEpochDay == null
                ? new CalendarFragment() : CalendarFragment.newInstance(pendingCalendarEpochDay);
        pendingCalendarEpochDay = null;
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.tab_container, fragment, TAG_CALENDAR)
                .commit();
    }

    private void removeCalendarFragment() {
        Fragment fragment = getSupportFragmentManager().findFragmentByTag(TAG_CALENDAR);
        if (fragment != null) {
            getSupportFragmentManager().beginTransaction().remove(fragment).commitNow();
        }
    }

    private void removeNotificationFragment() {
        Fragment fragment = getSupportFragmentManager().findFragmentByTag(TAG_NOTIFICATION);
        if (fragment != null) {
            getSupportFragmentManager().beginTransaction().remove(fragment).commitNow();
        }
    }
}
