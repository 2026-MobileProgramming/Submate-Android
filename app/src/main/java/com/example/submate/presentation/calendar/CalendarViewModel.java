package com.example.submate.presentation.calendar;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;
import com.example.submate.domain.model.BillingCycle;
import com.example.submate.domain.model.PaymentItem;
import com.example.submate.domain.model.SubscribeCategory;
import com.example.submate.domain.model.SubscribeItem;
import com.example.submate.domain.repository.PaymentRepository;
import com.example.submate.domain.repository.ResultCallback;
import com.example.submate.domain.repository.SubscribeRepository;
import com.example.submate.presentation.calendar.model.CalendarBillingType;
import com.example.submate.presentation.calendar.model.CalendarCategory;
import com.example.submate.presentation.calendar.model.CalendarPayment;
import com.example.submate.presentation.calendar.model.CalendarUiState;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.inject.Inject;
import dagger.hilt.android.lifecycle.HiltViewModel;

/** 캘린더 화면의 상태(보고 있는 연/월, 선택한 날짜, 결제 목록)를 관리한다. **/
@HiltViewModel
public class CalendarViewModel extends ViewModel {
    // 서버 결제 내역 조회는 최대 10년까지 가능
    private static final int PAYMENT_YEARS = 10;

    private final MutableLiveData<CalendarUiState> uiState = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final SubscribeRepository subscribeRepository;
    private final PaymentRepository paymentRepository;
    private final Observer<List<SubscribeItem>> subscribeObserver = list -> {
        subscriptions = list;
        publish();
        loadPayments();
    };
    private int todayYear;
    private int todayMonth;
    private int todayDay;
    private int todayKey;
    private List<SubscribeItem> subscriptions = Collections.emptyList();
    // 오늘까지 실제로 결제된 내역 (결제 당시 금액 그대로)
    private List<PaymentItem> paidPayments = Collections.emptyList();
    private boolean paymentErrorShown;
    private int year;
    private int month;
    private int selectedDay;

    @Inject
    public CalendarViewModel(SubscribeRepository subscribeRepository,
                             PaymentRepository paymentRepository) {
        this.subscribeRepository = subscribeRepository;
        this.paymentRepository = paymentRepository;
        updateToday();

        year = todayYear;
        month = todayMonth;
        selectedDay = todayDay;
        publish();
        subscribeRepository.observeSubscribeList().observeForever(subscribeObserver);
        subscribeRepository.refresh(null);
    }

    @Override
    protected void onCleared() {
        subscribeRepository.observeSubscribeList().removeObserver(subscribeObserver);
    }

    public LiveData<CalendarUiState> getUiState() {
        return uiState;
    }

    public void refreshToday() {
        if (!updateToday()) return;
        publish();
        loadPayments();
    }

    private boolean updateToday() {
        Calendar today = Calendar.getInstance();
        int key = CalendarPayment.dateKey(today.get(Calendar.YEAR),
                today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH));
        if (key == todayKey) return false;
        todayYear = today.get(Calendar.YEAR);
        todayMonth = today.get(Calendar.MONTH);
        todayDay = today.get(Calendar.DAY_OF_MONTH);
        todayKey = key;
        return true;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void onErrorMessageShown() {
        errorMessage.setValue(null);
    }

    public void showPreviousMonth() {
        month--;
        if (month < 0) {
            month = 11;
            year--;
        }
        selectedDay = defaultSelectedDay();
        publish();
    }

    public void showNextMonth() {
        month++;
        if (month > 11) {
            month = 0;
            year++;
        }
        selectedDay = defaultSelectedDay();
        publish();
    }

    public void showMonth(int year, int month) {
        this.year = year;
        this.month = month;
        selectedDay = defaultSelectedDay();
        publish();
    }

    public void selectDay(int day) {
        if (day < 1 || day > daysInMonth()) return;
        selectedDay = day;
        publish();
    }

    private int defaultSelectedDay() {
        return (year == todayYear && month == todayMonth) ? todayDay : 1;
    }

    public int getTodayYear() { return todayYear; }

    public int getTodayMonth() { return todayMonth; }

    public boolean isFutureMonth(int year, int month) {
        return year > todayYear || (year == todayYear && month > todayMonth);
    }

    public boolean isBeforeFirstRegistration(int year, int month) {
        return CalendarPayment.dateKey(year, month, 31) < firstPaymentKey();
    }

    public boolean isFutureYear(int year) {
        return year > todayYear;
    }

    public int getMonthTotal(int year, int month) {
        int total = 0;
        for (CalendarPayment payment : paymentsOf(year, month)) total += payment.getPrice();
        return total;
    }

    public int getYearTotal(int year) {
        int total = 0;
        for (int month = 0; month < 12; month++) total += getMonthTotal(year, month);
        return total;
    }

    private int daysInMonth() {
        return daysInMonth(year, month);
    }

    private static int daysInMonth(int year, int month) {
        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        calendar.set(year, month, 1);
        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
    }

    private int firstPaymentKey() {
        int first = Integer.MAX_VALUE;
        for (PaymentItem payment : paidPayments) {
            int key = toDateKey(payment.getPaidDate());
            if (key != 0) first = Math.min(first, key);
        }
        for (SubscribeItem item : subscriptions) {
            int key = toDateKey(item.isFreeTrial() ? item.getTrialEndDate() : item.getStartDate());
            if (key == 0) return 0;
            first = Math.min(first, key);
        }
        return first;
    }

    private void loadPayments() {
        String from = (todayYear - PAYMENT_YEARS + 1) + "-01-01";
        String to = String.format(Locale.US, "%d-%02d-%02d", todayYear, todayMonth + 1, todayDay);
        paymentRepository.getPayments(from, to, new ResultCallback<List<PaymentItem>>() {
            @Override
            public void onSuccess(List<PaymentItem> result) {
                paidPayments = result;
                paymentErrorShown = false;
                publish();
            }

            @Override
            public void onError(String message) {
                // 지난 결제를 못 불러와도 예정 결제는 그대로 보여주고, 안내만 한 번 띄운다.
                if (paymentErrorShown) return;
                paymentErrorShown = true;
                errorMessage.setValue("지난 결제 내역을 불러오지 못했어요. " + message);
            }
        });
    }

    private List<CalendarPayment> paymentsOf(int year, int month) {
        List<CalendarPayment> result = new ArrayList<>();
        addPaidPayments(result, year, month);
        addUpcomingPayments(result, year, month);
        return result;
    }

    /** 오늘까지는 결제 내역 API 기록으로 표시 (구독료나 환율이 바뀌어도 그때 금액 그대로) */
    private void addPaidPayments(List<CalendarPayment> result, int year, int month) {
        for (PaymentItem payment : paidPayments) {
            int key = toDateKey(payment.getPaidDate());
            if (key > todayKey || key / 100 != monthKey(year, month)) continue;
            CalendarBillingType type = payment.getBillingCycle() == BillingCycle.YEARLY
                    ? CalendarBillingType.YEARLY : CalendarBillingType.MONTHLY;
            result.add(new CalendarPayment(payment.getServiceName(),
                    toCalendarCategory(payment.getCategory()), type,
                    (int) payment.getAmountKrw(), key % 100, year, month,
                    payment.getCurrency(), payment.getAmount()));
        }
    }

    /** 내일부터는 구독 목록으로 계산 (현재 구독료, 현재 환율 기준) */
    private void addUpcomingPayments(List<CalendarPayment> result, int year, int month) {
        for (SubscribeItem item : subscriptions) {
            int day = upcomingDayIn(item, year, month);
            if (day == 0) continue;
            result.add(new CalendarPayment(item.getServiceName(),
                    toCalendarCategory(item.getCategory()), billingTypeOf(item),
                    (int) item.getKrwAmount(), day, year, month,
                    item.getCurrency(), item.getAmount()));
        }
    }

    private int upcomingDayIn(SubscribeItem item, int year, int month) {
        if (item.isFreeTrial()) {
            int key = toDateKey(item.getTrialEndDate());
            if (key / 100 != monthKey(year, month)) return 0;
            if (item.isCanceled() && key > todayKey) return 0;
            return key % 100;
        }

        int day = item.getPaymentDayIn(year, month + 1);
        if (day == 0) return 0;
        int key = CalendarPayment.dateKey(year, month, day);
        if (key <= todayKey) return 0;
        int start = toDateKey(item.getStartDate());
        if (start != 0 && key < start) return 0;

        int cancel = toDateKey(item.getCancelDate());
        if (cancel != 0 && key >= cancel) return 0;
        return day;
    }

    private static CalendarBillingType billingTypeOf(SubscribeItem item) {
        if (item.isFreeTrial()) return CalendarBillingType.FREE_TRIAL;
        return item.getBillingCycle() == BillingCycle.YEARLY
                ? CalendarBillingType.YEARLY : CalendarBillingType.MONTHLY;
    }

    private static CalendarCategory toCalendarCategory(SubscribeCategory category) {
        if (category == null) return CalendarCategory.ETC;
        return CalendarCategory.valueOf(category.name());
    }

    private static int toDateKey(String date) {
        if (date == null || date.length() < 10) return 0;
        try {
            return Integer.parseInt(date.substring(0, 4)) * 10000
                    + Integer.parseInt(date.substring(5, 7)) * 100
                    + Integer.parseInt(date.substring(8, 10));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static int monthKey(int year, int month) {
        return year * 100 + month + 1;
    }

    private void publish() {
        uiState.setValue(new CalendarUiState(year, month, selectedDay,
                todayYear, todayMonth, todayDay, paymentsOf(year, month)));
    }
}
