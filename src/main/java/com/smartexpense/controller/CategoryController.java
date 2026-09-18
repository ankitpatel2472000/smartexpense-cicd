package com.smartexpense.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.smartexpense.model.Category;
import com.smartexpense.service.CategoryService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(
            CategoryService categoryService) {

        this.categoryService = categoryService;
    }

    @GetMapping
    public String listCategories(Model model) {

        model.addAttribute(
            "categories",
            categoryService.getAllCategories()
        );

        return "categories";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {

        model.addAttribute(
            "category",
            new Category()
        );

        return "category-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
            "category",
            categoryService.getCategoryById(id)
        );

        return "category-form";
    }

    @PostMapping("/save")
    public String saveCategory(
            @Valid Category category,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            return "category-form";
        }

        try {

            categoryService.saveCategory(category);

        } catch (IllegalArgumentException ex) {

            model.addAttribute(
                "errorMessage",
                ex.getMessage()
            );

            return "category-form";
        }

        return "redirect:/categories";
    }

    @GetMapping("/delete/{id}")
    public String deleteCategory(
            @PathVariable Long id,
            Model model) {

        try {

            categoryService.deleteCategory(id);

        } catch (IllegalArgumentException ex) {

            model.addAttribute(
                "categories",
                categoryService.getAllCategories()
            );

            model.addAttribute(
                "errorMessage",
                ex.getMessage()
            );

            return "categories";
        }

        return "redirect:/categories";
    }
}