package com.smartexpense.controller;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.smartexpense.model.Budget;
import com.smartexpense.service.BudgetService;
import com.smartexpense.service.CategoryService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    private final CategoryService categoryService;

    public BudgetController(
            BudgetService budgetService,
            CategoryService categoryService) {

        this.budgetService = budgetService;

        this.categoryService =
                categoryService;
    }

    @GetMapping
    public String listBudgets(Model model) {

        model.addAttribute(
            "budgets",
            budgetService.getAllBudgets()
        );

        return "budgets";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {

        Budget budget = new Budget();

        budget.setMonth(
            LocalDate.now().getMonthValue()
        );

        budget.setYear(
            LocalDate.now().getYear()
        );

        model.addAttribute(
            "budget",
            budget
        );

        addCategories(model);

        return "budget-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
            "budget",
            budgetService.getBudgetById(id)
        );

        addCategories(model);

        return "budget-form";
    }

    @PostMapping("/save")
    public String saveBudget(
            @Valid Budget budget,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {

            addCategories(model);

            return "budget-form";
        }

        try {

            budgetService.saveBudget(budget);

        } catch (IllegalArgumentException ex) {

            model.addAttribute(
                "errorMessage",
                ex.getMessage()
            );

            addCategories(model);

            return "budget-form";
        }

        return "redirect:/budgets";
    }

    @GetMapping("/delete/{id}")
    public String deleteBudget(
            @PathVariable Long id) {

        budgetService.deleteBudget(id);

        return "redirect:/budgets";
    }

    private void addCategories(Model model) {

        model.addAttribute(
            "categories",
            categoryService.getAllCategories()
        );
    }
}