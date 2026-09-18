package com.smartexpense.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.smartexpense.exception.ResourceNotFoundException;
import com.smartexpense.model.Category;
import com.smartexpense.repository.BudgetRepository;
import com.smartexpense.repository.CategoryRepository;
import com.smartexpense.repository.TransactionRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    private final TransactionRepository transactionRepository;

    private final BudgetRepository budgetRepository;

    public CategoryService(
            CategoryRepository categoryRepository,
            TransactionRepository transactionRepository,
            BudgetRepository budgetRepository) {

        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
    }

    public List<Category> getAllCategories() {

        return categoryRepository.findAll();
    }

    public Category getCategoryById(Long id) {

        return categoryRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Category with ID " + id
                        + " was not found."
                    )
                );
    }

    public Category saveCategory(Category category) {

        String categoryName = category.getName().trim();

        category.setName(categoryName);

        if (category.getId() == null) {

            if (categoryRepository
                    .existsByNameIgnoreCase(categoryName)) {

                throw new IllegalArgumentException(
                    "A category with this name already exists."
                );
            }

        } else {

            if (categoryRepository
                    .existsByNameIgnoreCaseAndIdNot(
                        categoryName,
                        category.getId()
                    )) {

                throw new IllegalArgumentException(
                    "A category with this name already exists."
                );
            }
        }

        return categoryRepository.save(category);
    }

    public void deleteCategory(Long id) {

        getCategoryById(id);

        if (transactionRepository.existsByCategoryId(id)) {

            throw new IllegalArgumentException(
                "This category cannot be deleted because "
                + "transactions are using it."
            );
        }

        if (budgetRepository.existsByCategoryId(id)) {

            throw new IllegalArgumentException(
                "This category cannot be deleted because "
                + "budgets are using it."
            );
        }

        categoryRepository.deleteById(id);
    }
}