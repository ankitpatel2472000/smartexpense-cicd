package com.smartexpense.controller;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.smartexpense.model.Transaction;
import com.smartexpense.model.TransactionType;
import com.smartexpense.service.CategoryService;
import com.smartexpense.service.TransactionService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    private final CategoryService categoryService;

    public TransactionController(
            TransactionService transactionService,
            CategoryService categoryService) {

        this.transactionService =
                transactionService;

        this.categoryService =
                categoryService;
    }

    @GetMapping
    public String listTransactions(Model model) {

        model.addAttribute(
            "transactions",
            transactionService.getAllTransactions()
        );

        return "transactions";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {

        Transaction transaction =
                new Transaction();

        transaction.setTransactionDate(
            LocalDate.now()
        );

        model.addAttribute(
            "transaction",
            transaction
        );

        addFormData(model);

        return "transaction-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
            "transaction",
            transactionService
                .getTransactionById(id)
        );

        addFormData(model);

        return "transaction-form";
    }

    @PostMapping("/save")
    public String saveTransaction(
            @Valid Transaction transaction,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {

            addFormData(model);

            return "transaction-form";
        }

        try {

            transactionService
                .saveTransaction(transaction);

        } catch (IllegalArgumentException ex) {

            model.addAttribute(
                "errorMessage",
                ex.getMessage()
            );

            addFormData(model);

            return "transaction-form";
        }

        return "redirect:/transactions";
    }

    @GetMapping("/delete/{id}")
    public String deleteTransaction(
            @PathVariable Long id) {

        transactionService
            .deleteTransaction(id);

        return "redirect:/transactions";
    }

    private void addFormData(Model model) {

        model.addAttribute(
            "categories",
            categoryService.getAllCategories()
        );

        model.addAttribute(
            "transactionTypes",
            TransactionType.values()
        );
    }
}