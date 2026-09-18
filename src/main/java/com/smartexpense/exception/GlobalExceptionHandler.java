package com.smartexpense.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(
            ResourceNotFoundException ex,
            Model model) {

        model.addAttribute(
                "errorTitle",
                "Resource Not Found"
        );

        model.addAttribute(
                "errorMessage",
                ex.getMessage()
        );

        return "error";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDatabaseError(
            DataIntegrityViolationException ex,
            Model model) {

        model.addAttribute(
                "errorTitle",
                "Database Error"
        );

        model.addAttribute(
                "errorMessage",
                "The requested operation could not be completed "
                + "because it conflicts with existing database data."
        );

        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneralError(
            Exception ex,
            Model model) {

        model.addAttribute(
                "errorTitle",
                "Unexpected Error"
        );

        model.addAttribute(
                "errorMessage",
                "Something went wrong. Please return to the "
                + "dashboard and try again."
        );

        return "error";
    }
}