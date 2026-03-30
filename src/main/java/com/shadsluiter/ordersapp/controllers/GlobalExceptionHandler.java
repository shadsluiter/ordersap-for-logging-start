package com.shadsluiter.ordersapp.controllers;

import com.shadsluiter.ordersapp.exceptions.DataAccessException;
import com.shadsluiter.ordersapp.exceptions.InvalidInputException;
import com.shadsluiter.ordersapp.exceptions.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleNotFound(ResourceNotFoundException ex, Model model) {
        logger.warn("Resource not found: {}", ex.getMessage());
        model.addAttribute("pageTitle", "Not Found");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(InvalidInputException.class)
    public String handleInvalidInput(InvalidInputException ex, Model model) {
        logger.warn("Invalid input: {}", ex.getMessage());
        model.addAttribute("pageTitle", "Invalid Input");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(DataAccessException.class)
    public String handleDataAccess(DataAccessException ex, Model model) {
        logger.error("Data access failure: {}", ex.getMessage(), ex);
        model.addAttribute("pageTitle", "Database Error");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneral(Exception ex, Model model) {
        logger.error("Unexpected application error", ex);
        model.addAttribute("pageTitle", "Application Error");
        model.addAttribute("errorMessage", "Something went wrong.");
        return "error";
    }
}