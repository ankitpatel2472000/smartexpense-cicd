package com.smartexpense.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartexpense.model.Budget;

public interface BudgetRepository
        extends JpaRepository<Budget, Long> {

    List<Budget> findAllByOrderByYearDescMonthDesc();

    boolean existsByCategoryId(Long categoryId);

    boolean existsByCategoryIdAndMonthAndYear(
            Long categoryId,
            Integer month,
            Integer year
    );

    boolean existsByCategoryIdAndMonthAndYearAndIdNot(
            Long categoryId,
            Integer month,
            Integer year,
            Long id
    );
}