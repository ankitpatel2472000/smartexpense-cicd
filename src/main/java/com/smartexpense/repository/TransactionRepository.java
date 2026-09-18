package com.smartexpense.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartexpense.model.Transaction;
import com.smartexpense.model.TransactionType;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    List<Transaction> findAllByOrderByTransactionDateDescIdDesc();

    List<Transaction> findTop5ByOrderByTransactionDateDescIdDesc();

    List<Transaction> findByType(TransactionType type);

    List<Transaction> findByTransactionDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    boolean existsByCategoryId(Long categoryId);
}