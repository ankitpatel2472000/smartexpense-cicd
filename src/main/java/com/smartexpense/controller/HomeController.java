package com.smartexpense.controller;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.smartexpense.service.ReportService;
import com.smartexpense.service.TransactionService;

@Controller
public class HomeController {

    private final ReportService reportService;

    private final TransactionService transactionService;

    public HomeController(
            ReportService reportService,
            TransactionService transactionService) {

        this.reportService = reportService;
        this.transactionService =
                transactionService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {

        String currentMonth =
                YearMonth.now()
                .format(
                    DateTimeFormatter.ofPattern(
                        "MMMM yyyy",
                        Locale.ENGLISH
                    )
                );

        model.addAttribute(
            "currentMonth",
            currentMonth
        );

        model.addAttribute(
            "totalIncome",
            reportService.getCurrentMonthIncome()
        );

        model.addAttribute(
            "totalExpense",
            reportService.getCurrentMonthExpense()
        );

        model.addAttribute(
            "balance",
            reportService.getCurrentMonthBalance()
        );

        model.addAttribute(
            "recentTransactions",
            transactionService.getLatestTransactions()
        );

        model.addAttribute(
            "categorySummary",
            reportService.getCategoryExpenseSummary()
        );

        return "index";
    }
}