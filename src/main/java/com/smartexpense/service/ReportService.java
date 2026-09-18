package com.smartexpense.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.smartexpense.dto.CategorySummaryDTO;
import com.smartexpense.model.Transaction;
import com.smartexpense.model.TransactionType;
import com.smartexpense.repository.TransactionRepository;

@Service
public class ReportService {

    private final TransactionRepository transactionRepository;

    public ReportService(
            TransactionRepository transactionRepository) {

        this.transactionRepository =
                transactionRepository;
    }

    public BigDecimal getCurrentMonthIncome() {

        return calculateCurrentMonthTotal(
                TransactionType.INCOME
        );
    }

    public BigDecimal getCurrentMonthExpense() {

        return calculateCurrentMonthTotal(
                TransactionType.EXPENSE
        );
    }

    public BigDecimal getCurrentMonthBalance() {

        return getCurrentMonthIncome()
                .subtract(
                    getCurrentMonthExpense()
                );
    }

    private BigDecimal calculateCurrentMonthTotal(
            TransactionType type) {

        YearMonth currentMonth = YearMonth.now();

        LocalDate start =
                currentMonth.atDay(1);

        LocalDate end =
                currentMonth.atEndOfMonth();

        List<Transaction> transactions =
                transactionRepository
                .findByTransactionDateBetween(
                    start,
                    end
                );

        return transactions.stream()
                .filter(t -> t.getType() == type)
                .map(Transaction::getAmount)
                .reduce(
                    BigDecimal.ZERO,
                    BigDecimal::add
                );
    }

    public List<CategorySummaryDTO>
            getCategoryExpenseSummary() {

        List<Transaction> transactions =
                transactionRepository.findAll();

        Map<String, BigDecimal> categoryTotals =
                new LinkedHashMap<>();

        for (Transaction transaction : transactions) {

            if (transaction.getType()
                    == TransactionType.EXPENSE) {

                String categoryName =
                        transaction
                        .getCategory()
                        .getName();

                categoryTotals.put(
                    categoryName,
                    categoryTotals.getOrDefault(
                        categoryName,
                        BigDecimal.ZERO
                    ).add(
                        transaction.getAmount()
                    )
                );
            }
        }

        BigDecimal totalExpense =
                categoryTotals.values()
                .stream()
                .reduce(
                    BigDecimal.ZERO,
                    BigDecimal::add
                );

        List<CategorySummaryDTO> result =
                new ArrayList<>();

        for (Map.Entry<String, BigDecimal> entry
                : categoryTotals.entrySet()) {

            double percentage = 0;

            if (totalExpense.compareTo(
                    BigDecimal.ZERO) > 0) {

                percentage = entry.getValue()
                    .multiply(
                        BigDecimal.valueOf(100)
                    )
                    .divide(
                        totalExpense,
                        2,
                        RoundingMode.HALF_UP
                    )
                    .doubleValue();
            }

            result.add(
                new CategorySummaryDTO(
                    entry.getKey(),
                    entry.getValue(),
                    percentage
                )
            );
        }

        return result;
    }
}