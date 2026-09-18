package com.smartexpense.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartexpense.exception.ResourceNotFoundException;
import com.smartexpense.model.Category;
import com.smartexpense.model.Transaction;
import com.smartexpense.repository.CategoryRepository;
import com.smartexpense.repository.TransactionRepository;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    private final CategoryRepository categoryRepository;

    public TransactionService(
            TransactionRepository transactionRepository,
            CategoryRepository categoryRepository) {

        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Transaction> getAllTransactions() {

        return transactionRepository
                .findAllByOrderByTransactionDateDescIdDesc();
    }

    public List<Transaction> getLatestTransactions() {

        return transactionRepository
                .findTop5ByOrderByTransactionDateDescIdDesc();
    }

    public Transaction getTransactionById(Long id) {

        return transactionRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Transaction with ID "
                        + id
                        + " was not found."
                    )
                );
    }

    @Transactional
    public Transaction saveTransaction(
            Transaction transaction) {

        if (transaction.getCategory() == null
                || transaction.getCategory().getId() == null) {

            throw new IllegalArgumentException(
                "Please select a category."
            );
        }

        Category category = categoryRepository
                .findById(
                    transaction.getCategory().getId()
                )
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Selected category does not exist."
                    )
                );

        transaction.setCategory(category);

        return transactionRepository.save(transaction);
    }

    public void deleteTransaction(Long id) {

        Transaction transaction =
                getTransactionById(id);

        transactionRepository.delete(transaction);
    }

    public List<Transaction> getTransactionsBetween(
            LocalDate start,
            LocalDate end) {

        return transactionRepository
                .findByTransactionDateBetween(
                    start,
                    end
                );
    }
}