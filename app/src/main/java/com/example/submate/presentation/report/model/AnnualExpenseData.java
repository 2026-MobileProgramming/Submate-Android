package com.example.submate.presentation.report.model;

import com.example.submate.domain.model.SubscribeCategory;

import java.util.List;
import java.util.Map;

public final class AnnualExpenseData {

    private final long totalExpense;
    private final long monthlyAverage;
    private final List<MonthlyExpense> monthlyExpenses;
    private final List<CategoryExpense> categoryExpenses;

    public AnnualExpenseData(long totalExpense, long monthlyAverage,
                             List<MonthlyExpense> monthlyExpenses,
                             List<CategoryExpense> categoryExpenses) {
        this.totalExpense = totalExpense;
        this.monthlyAverage = monthlyAverage;
        this.monthlyExpenses = monthlyExpenses;
        this.categoryExpenses = categoryExpenses;
    }

    public long getTotalExpense() {
        return totalExpense;
    }

    public long getMonthlyAverage() {
        return monthlyAverage;
    }

    public List<MonthlyExpense> getMonthlyExpenses() {
        return monthlyExpenses;
    }

    public List<CategoryExpense> getCategoryExpenses() {
        return categoryExpenses;
    }

    public static final class MonthlyExpense {

        private final int month;
        private final long totalExpense;
        private final boolean future;
        private final Map<SubscribeCategory, Long> expenses;

        public MonthlyExpense(int month, long totalExpense, boolean future,
                              Map<SubscribeCategory, Long> expenses) {
            this.month = month;
            this.totalExpense = totalExpense;
            this.future = future;
            this.expenses = expenses;
        }

        public int getMonth() {
            return month;
        }

        public long getTotalExpense() {
            return totalExpense;
        }

        public boolean isFuture() {
            return future;
        }

        public long getExpense(SubscribeCategory category) {
            return expenses.getOrDefault(category, 0L);
        }
    }

    public static final class CategoryExpense {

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
