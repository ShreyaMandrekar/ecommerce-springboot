package com.example.demo.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.servlet.http.HttpServletResponse;

@ControllerAdvice
public class GlobalExceptionHandler {

    
    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(ResourceNotFoundException ex, Model model, HttpServletResponse response) {

        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        model.addAttribute("errorTitle", "Not Found");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("statusCode", 404);

        return "error/error";
    }

  
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public String handleValidationErrors(MethodArgumentNotValidException ex, Model model,HttpServletResponse response)  {

    	response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        model.addAttribute("errorTitle", "Validation Failed");
        model.addAttribute("errorMessage", "Invalid input provided.");
        model.addAttribute("statusCode", 400);
       
        return "error/error";
    }
    
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public String handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                     Model model,
                                     HttpServletResponse response) {

        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        model.addAttribute("errorTitle", "Bad Request");
        model.addAttribute("errorMessage", "Invalid URL parameter.");

       
        return "error/error";
    }
    
    
    @ExceptionHandler(BusinessException.class)
    public String handleBusiness(BusinessException ex, Model model,HttpServletResponse response) {
    	response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        model.addAttribute("errorTitle", "Operation Not Allowed");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("statusCode", 400);
       
        return "error/error";
    }

    @ExceptionHandler(UnauthorizedException.class)
    public String handleUnauthorized(UnauthorizedException ex, Model model,HttpServletResponse response) {
    	response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        model.addAttribute("errorTitle", "Unauthorized");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("statusCode", 403);
        
        return "error/error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneralException(Exception ex, Model model,HttpServletResponse response) {


        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        model.addAttribute("errorTitle", "Internal Server Error");
        model.addAttribute("errorMessage", "Something went wrong. Please try again later.");
        model.addAttribute("statusCode", 500);
       
        return "error/error";
    }
    
}