package com.example.submate.presentation.report.model;

import com.example.submate.domain.model.SubscribeCategory;

import java.util.List;

public class AllExpenseData {

    // 전체 누적 지출 금액
    private final long totalExpense;

    // 구독 서비스 개수
    private final int serviceCount;

    // 연도별 지출 목록
    private final List<YearlyExpense> yearlyExpenses;

    // 카테고리별 누적 지출 목록
    private final List<CategoryExpense> categoryExpenses;

    public AllExpenseData(
            long totalExpense,
            int serviceCount,
            List<YearlyExpense> yearlyExpenses,
            List<CategoryExpense> categoryExpenses
    ) {
        this.totalExpense = totalExpense;
        this.serviceCount = serviceCount;
        this.yearlyExpenses = yearlyExpenses;
        this.categoryExpenses = categoryExpenses;
    }

    public long getTotalExpense() {
        return totalExpense;
    }

    public int getServiceCount() {
        return serviceCount;
    }

    public List<YearlyExpense> getYearlyExpenses() {
        return yearlyExpenses;
    }

    public List<CategoryExpense> getCategoryExpenses() {
        return categoryExpenses;
    }

    // 연도별 지출 데이터
    public static class YearlyExpense {

        private final int year;
        private final long amount;
        private final Long expectedAmount;

        public YearlyExpense(int year, long amount, Long expectedAmount) {
            this.year = year;
            this.amount = amount;
            this.expectedAmount = expectedAmount;
        }

        public int getYear() {
            return year;
        }

        public long getAmount() {
            return amount;
        }

        public Long getExpectedAmount() {
            return expectedAmount;
        }
    }

    // 카테고리별 지출 데이터
    public static class CategoryExpense {

        private final SubscribeCategory category;
        private final long amount;
        private final Integer ratio;

        public CategoryExpense(SubscribeCategory category, long amount, Integer ratio) {
            this.category = category;
            this.amount = amount;
            this.ratio = ratio;
        }

        public SubscribeCategory getCategory() {
            return category;
        }

        public String getCategoryName() {
            return category.getLabel();
        }

        public long getAmount() {
            return amount;
        }

        public Integer getRatio() {
            return ratio;
        }
    }
}
