package com.example.submate.presentation.report;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.submate.R;
import com.example.submate.core.util.UsageDateRange;
import com.example.submate.core.util.UsageStatsUtil;
import com.example.submate.data.dto.report.AllReportResponse;
import com.example.submate.data.dto.report.MonthlyReportResponse;
import com.example.submate.data.dto.report.ReportCategoryResponse;
import com.example.submate.data.dto.report.YearlyReportResponse;
import com.example.submate.data.network.ReportApi;
import com.example.submate.domain.model.SubscribeCategory;
import com.example.submate.domain.model.SubscribeItem;
import com.example.submate.domain.model.SubscribeStatus;
import com.example.submate.domain.repository.ResultCallback;
import com.example.submate.domain.repository.SubscribeRepository;
import com.example.submate.domain.repository.InstalledAppRepository;
import com.example.submate.presentation.report.model.AllExpenseData;
import com.example.submate.presentation.report.model.AnnualExpenseData;
import com.example.submate.presentation.report.model.UsageReportItem;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import dagger.hilt.android.qualifiers.ApplicationContext;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@HiltViewModel
public class ReportViewModel extends ViewModel {

    private final SubscribeRepository repository;
    private final InstalledAppRepository installedAppRepository;
    private final ReportApi reportApi;
    private final Context appContext;
    private final MutableLiveData<String> allExpensePeriod = new MutableLiveData<>();
    private final MutableLiveData<AllExpenseData> allExpense = new MutableLiveData<>();
    private final MutableLiveData<MonthlyExpenseState> monthlyExpense = new MutableLiveData<>();
    private final MutableLiveData<AnnualExpenseState> annualExpense = new MutableLiveData<>();
    private Call<MonthlyReportResponse> monthlyReportRequest;
    private Call<YearlyReportResponse> annualReportRequest;
    private Call<AllReportResponse> allReportRequest;
    private final MediatorLiveData<MonthlyUsageReport> monthlyUsage = new MediatorLiveData<>();
    private final ExecutorService usageExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Calendar usageMonth;
    private Future<?> usageQuery;
    private int usageRequestId;

    // 실제 구독 목록
    private final LiveData<List<SubscribeItem>> subscribeList;

    @Inject
    public ReportViewModel(
            @ApplicationContext Context appContext,
            SubscribeRepository repository,
            InstalledAppRepository installedAppRepository,
            ReportApi reportApi
    ) {
        this.appContext = appContext;
        this.repository = repository;
        this.installedAppRepository = installedAppRepository;
        this.reportApi = reportApi;

        // 구독 목록 관찰
        subscribeList = repository.observeSubscribeList();
        monthlyUsage.addSource(subscribeList, items -> refreshMonthlyUsage());
        monthlyUsage.addSource(installedAppRepository.observeInstalledApps(), apps -> refreshMonthlyUsage());

        // 설치된 앱 목록 갱신
        installedAppRepository.refresh();

        // 실제 구독 데이터 불러오기
        refresh();
    }

    // 구독 데이터 새로고침
    public void refresh() {
        repository.refresh(new ResultCallback<List<SubscribeItem>>() {
            @Override
            public void onSuccess(List<SubscribeItem> result) {
                // Repository가 LiveData를 갱신하므로 별도 처리 불필요
            }

            @Override
            public void onError(String message) {
                // 데이터 조회 실패 시 현재 목록 유지
            }
        });
    }

    public LiveData<MonthlyUsageReport> getMonthlyUsage() {
        return monthlyUsage;
    }

    public LiveData<MonthlyExpenseState> getMonthlyExpense() {
        return monthlyExpense;
    }

    public void loadMonthlyExpense(Calendar date) {
        int year = date.get(Calendar.YEAR);
        int month = date.get(Calendar.MONTH) + 1;
        Call<MonthlyReportResponse> previousRequest = monthlyReportRequest;
        monthlyReportRequest = reportApi.getMonthlyReport(year, month);
        if (previousRequest != null) {
            previousRequest.cancel();
        }
        monthlyExpense.setValue(new MonthlyExpenseState(null, R.string.report_monthly_loading));
        monthlyReportRequest.enqueue(new Callback<MonthlyReportResponse>() {
            @Override
            public void onResponse(Call<MonthlyReportResponse> call,
                                   Response<MonthlyReportResponse> response) {
                MonthlyReportResponse report = response.body();
                if (response.isSuccessful() && report != null && report.year == year && report.month == month) {
                    publishMonthlyExpense(call, new MonthlyExpenseState(report, 0));
                } else {
                    onFailure(call, null);
                }
            }

            @Override
            public void onFailure(Call<MonthlyReportResponse> call, Throwable error) {
                publishMonthlyExpense(call, new MonthlyExpenseState(null, R.string.report_monthly_error));
            }
        });
    }

    private void publishMonthlyExpense(Call<MonthlyReportResponse> call, MonthlyExpenseState state) {
        if (call == monthlyReportRequest && !call.isCanceled()) {
            monthlyReportRequest = null;
            monthlyExpense.setValue(state);
        }
    }

    static final class MonthlyExpenseState {
        final MonthlyReportResponse report;
        final int statusMessage;

        MonthlyExpenseState(MonthlyReportResponse report, int statusMessage) {
            this.report = report;
            this.statusMessage = statusMessage;
        }
    }

    public LiveData<AnnualExpenseState> getAnnualExpense() {
        return annualExpense;
    }

    public void loadAnnualExpense(int year) {
        Call<YearlyReportResponse> previousRequest = annualReportRequest;
        Call<YearlyReportResponse> request = reportApi.getYearlyReport(year);
        annualReportRequest = request;
        if (previousRequest != null) {
            previousRequest.cancel();
        }
        annualExpense.setValue(new AnnualExpenseState(year, null, R.string.report_yearly_loading));
        request.enqueue(new Callback<YearlyReportResponse>() {
            @Override
            public void onResponse(Call<YearlyReportResponse> call,
                                   Response<YearlyReportResponse> response) {
                YearlyReportResponse report = response.body();
                if (response.isSuccessful() && report != null && report.year == year) {
                    publishAnnualExpense(call, new AnnualExpenseState(year, toAnnualExpenseData(report), 0));
                } else {
                    publishError(call);
                }
            }

            @Override
            public void onFailure(Call<YearlyReportResponse> call, Throwable error) {
                publishError(call);
            }

            private void publishError(Call<YearlyReportResponse> call) {
                publishAnnualExpense(call,
                        new AnnualExpenseState(year, null, R.string.report_yearly_error));
            }
        });
    }

    private void publishAnnualExpense(Call<YearlyReportResponse> call, AnnualExpenseState state) {
        if (call == annualReportRequest && !call.isCanceled()) {
            annualReportRequest = null;
            annualExpense.setValue(state);
        }
    }

    private AnnualExpenseData toAnnualExpenseData(YearlyReportResponse report) {
        YearlyReportResponse.Month[] monthsByNumber = new YearlyReportResponse.Month[12];
        for (YearlyReportResponse.Month month : report.getMonths()) {
            if (month != null && month.month >= 1 && month.month <= monthsByNumber.length) {
                monthsByNumber[month.month - 1] = month;
            }
        }

        List<AnnualExpenseData.MonthlyExpense> months = new ArrayList<>(monthsByNumber.length);
        for (int index = 0; index < monthsByNumber.length; index++) {
            YearlyReportResponse.Month month = monthsByNumber[index];
            Map<SubscribeCategory, Long> amounts = new EnumMap<>(SubscribeCategory.class);
            if (month != null) {
                for (ReportCategoryResponse category : month.getCategories()) {
                    if (category != null && category.amountKrw > 0) {
                        amounts.merge(toSubscribeCategory(category.category), category.amountKrw, Long::sum);
                    }
                }
            }
            months.add(new AnnualExpenseData.MonthlyExpense(index + 1,
                    month == null ? 0 : month.amountKrw, month != null && month.future, amounts));
        }

        List<AnnualExpenseData.CategoryExpense> categories = new ArrayList<>();
        for (ReportCategoryResponse category : report.getCategories()) {
            if (category != null && category.amountKrw > 0) {
                categories.add(new AnnualExpenseData.CategoryExpense(
                        toSubscribeCategory(category.category), category.amountKrw, category.ratio));
            }
        }
        return new AnnualExpenseData(report.totalAmountKrw,
                report.monthlyAverageKrw, months, categories);
    }

    static final class AnnualExpenseState {
        final int year;
        final AnnualExpenseData report;
        final int statusMessage;

        AnnualExpenseState(int year, AnnualExpenseData report, int statusMessage) {
            this.year = year;
            this.report = report;
            this.statusMessage = statusMessage;
        }
    }

    public LiveData<String> getAllExpensePeriod() {
        return allExpensePeriod;
    }

    public LiveData<AllExpenseData> getAllExpense() {
        return allExpense;
    }

    public void loadAllExpense() {
        if (allReportRequest != null) {
            return;
        }

        allExpensePeriod.setValue(appContext.getString(R.string.report_period_loading));
        allExpense.setValue(null);
        allReportRequest = reportApi.getAllReport();
        allReportRequest.enqueue(new Callback<AllReportResponse>() {
            @Override
            public void onResponse(Call<AllReportResponse> call, Response<AllReportResponse> response) {
                allReportRequest = null;
                AllReportResponse report = response.body();
                if (!response.isSuccessful() || report == null) {
                    showAllExpensePeriodError();
                    return;
                }

                allExpense.setValue(toAllExpenseData(report));
                updateAllExpensePeriod(report.getStartMonth());
            }

            @Override
            public void onFailure(Call<AllReportResponse> call, Throwable error) {
                allReportRequest = null;
                if (!call.isCanceled()) {
                    showAllExpensePeriodError();
                }
            }
        });
    }

    private void updateAllExpensePeriod(String startMonth) {
        if (startMonth == null || startMonth.trim().isEmpty()) {
            allExpensePeriod.setValue(appContext.getString(R.string.report_period_empty));
            return;
        }

        startMonth = startMonth.trim();
        if (!startMonth.matches("[0-9]{4}[-.](0[1-9]|1[0-2])")) {
            showAllExpensePeriodError();
            return;
        }

        allExpensePeriod.setValue(appContext.getString(
                R.string.report_period_from_month, startMonth.replace('-', '.')));
    }

    private AllExpenseData toAllExpenseData(AllReportResponse report) {
        List<AllExpenseData.YearlyExpense> years = new ArrayList<>();
        for (AllReportResponse.Year year : report.getYears()) {
            years.add(new AllExpenseData.YearlyExpense(
                    year.year, year.amountKrw, year.expectedAmountKrw));
        }
        years.sort(Comparator.comparingInt(AllExpenseData.YearlyExpense::getYear));

        List<AllExpenseData.CategoryExpense> categories = new ArrayList<>();
        for (ReportCategoryResponse category : report.getCategories()) {
            categories.add(new AllExpenseData.CategoryExpense(
                    toSubscribeCategory(category.category), category.amountKrw, category.ratio));
        }

        return new AllExpenseData(report.getTotalAmountKrw(), report.getSubscriptionCount(),
                years, categories);
    }

    static SubscribeCategory toSubscribeCategory(String category) {
        if (category != null) {
            for (SubscribeCategory knownCategory : SubscribeCategory.values()) {
                if (knownCategory.name().equals(category)) {
                    return knownCategory;
                }
            }
        }
        return SubscribeCategory.ETC;
    }

    private void showAllExpensePeriodError() {
        allExpensePeriod.setValue(appContext.getString(R.string.report_period_error));
    }

    public void loadMonthlyUsage(Calendar month) {
        usageMonth = (Calendar) month.clone();
        refreshMonthlyUsage();
    }

    private void refreshMonthlyUsage() {
        List<SubscribeItem> items = subscribeList.getValue();
        if (usageMonth == null || items == null) return;

        int requestId = ++usageRequestId;
        if (usageQuery != null) usageQuery.cancel(true);
        Calendar month = (Calendar) usageMonth.clone();
        List<SubscribeItem> subscriptions = new ArrayList<>(items);
        usageQuery = usageExecutor.submit(() -> {
            MonthlyUsageReport result = buildMonthlyUsage(month, subscriptions);
            mainHandler.post(() -> {
                if (requestId == usageRequestId) monthlyUsage.setValue(result);
            });
        });
        monthlyUsage.setValue(null);
    }

    private MonthlyUsageReport buildMonthlyUsage(Calendar month, List<SubscribeItem> subscriptions) {
        UsageDateRange monthRange = UsageDateRange.forMonth(month, System.currentTimeMillis());
        Map<String, SubscribeItem> subscriptionsByPackage = new LinkedHashMap<>();
        Map<String, List<UsageDateRange>> periodsByPackage = new LinkedHashMap<>();
        int unlinkedCount = 0;
        for (SubscribeItem subscription : subscriptions) {
            if (subscription.isCanceled() && subscription.getCancelDate() == null) continue;
            String createdAt = subscription.getStatus() == SubscribeStatus.ACTIVE
                    ? subscription.getCreatedAt() : null;
            UsageDateRange period = monthRange.intersect(
                    month, subscription.getStartDate(), subscription.getCancelDate(), createdAt);
            if (period == null) continue;
            String packageName = installedAppRepository.resolvePackageName(subscription);
            if (packageName.isEmpty()) {
                unlinkedCount++;
            } else {
                subscriptionsByPackage.putIfAbsent(packageName, subscription);
                periodsByPackage.computeIfAbsent(packageName, key -> new ArrayList<>()).add(period);
            }
        }

        Map<String, Long> usage = UsageStatsUtil.queryMonthlyUsageMillis(
                appContext, monthRange, periodsByPackage);
        if (usage == null) {
            return new MonthlyUsageReport(Collections.emptyList(), unlinkedCount, true);
        }

        long maxUsage = 0;
        for (long duration : usage.values()) {
            maxUsage = Math.max(maxUsage, duration);
        }

        List<UsageReportItem> rows = new ArrayList<>();
        for (Map.Entry<String, SubscribeItem> entry : subscriptionsByPackage.entrySet()) {
            long duration = usage.getOrDefault(entry.getKey(), 0L);
            SubscribeItem subscription = entry.getValue();
            String name = subscription.getServiceName();
            String icon = name.isEmpty() ? "" : name.substring(0, name.offsetByCodePoints(0, 1));
            int color = ReportCategoryColors.getColor(appContext, subscription.getCategory());
            int percent = maxUsage == 0 ? 0 : (int) Math.round(100.0 * duration / maxUsage);
            rows.add(new UsageReportItem(name, icon, duration, percent, color, color));
        }
        rows.sort(Comparator.comparingLong(UsageReportItem::getUsageMillis).reversed());
        return new MonthlyUsageReport(rows, unlinkedCount, false);
    }

    @Override
    protected void onCleared() {
        if (monthlyReportRequest != null) {
            monthlyReportRequest.cancel();
        }
        if (annualReportRequest != null) {
            annualReportRequest.cancel();
        }
        if (allReportRequest != null) {
            allReportRequest.cancel();
        }
        usageRequestId++;
        usageExecutor.shutdownNow();
        super.onCleared();
    }

    public static final class MonthlyUsageReport {
        public final List<UsageReportItem> items;
        public final int unlinkedSubscriptionCount;
        public final boolean queryFailed;

        private MonthlyUsageReport(List<UsageReportItem> items, int unlinkedSubscriptionCount,
                                   boolean queryFailed) {
            this.items = Collections.unmodifiableList(items);
            this.unlinkedSubscriptionCount = unlinkedSubscriptionCount;
            this.queryFailed = queryFailed;
        }
    }

}
