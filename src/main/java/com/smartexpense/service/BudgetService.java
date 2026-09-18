package com.smartexpense.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartexpense.exception.ResourceNotFoundException;
import com.smartexpense.model.Budget;
import com.smartexpense.model.Category;
import com.smartexpense.repository.BudgetRepository;
import com.smartexpense.repository.CategoryRepository;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;

    private final CategoryRepository categoryRepository;

    public BudgetService(
            BudgetRepository budgetRepository,
            CategoryRepository categoryRepository) {

        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Budget> getAllBudgets() {

        return budgetRepository
                .findAllByOrderByYearDescMonthDesc();
    }

    public Budget getBudgetById(Long id) {

        return budgetRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Budget with ID "
                        + id
                        + " was not found."
                    )
                );
    }

    @Transactional
    public Budget saveBudget(Budget budget) {

        if (budget.getCategory() == null
                || budget.getCategory().getId() == null) {

            throw new IllegalArgumentException(
                "Please select a category."
            );
        }

        Long categoryId =
                budget.getCategory().getId();

        Category category =
                categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Selected category does not exist."
                    )
                );

        if (budget.getId() == null) {

            if (budgetRepository
                    .existsByCategoryIdAndMonthAndYear(
                        categoryId,
                        budget.getMonth(),
                        budget.getYear()
                    )) {

                throw new IllegalArgumentException(
                    "A budget already exists for this "
                    + "category, month and year."
                );
            }

        } else {

            if (budgetRepository
                    .existsByCategoryIdAndMonthAndYearAndIdNot(
                        categoryId,
                        budget.getMonth(),
                        budget.getYear(),
                        budget.getId()
                    )) {

                throw new IllegalArgumentException(
                    "A budget already exists for this "
                    + "category, month and year."
                );
            }
        }

        budget.setCategory(category);

        return budgetRepository.save(budget);
    }

    public void deleteBudget(Long id) {

        Budget budget = getBudgetById(id);

        budgetRepository.delete(budget);
    }
}