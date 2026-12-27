package com.cwm.studentmanagement.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

@ControllerAdvice(basePackages = "com.cwm.studentmanagement.controller")
public class GlobalExceptionHandler {
	
	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
	
	@ExceptionHandler(CsrfException.class)
	public String csrfExceptionHandler(CsrfException ex, RedirectAttributes redirectAttributes) {
		log.warn("CSRF validation failed: {}", ex.getMessage());
		redirectAttributes.addFlashAttribute("message", "Session expired, please log in again.");
		return "redirect:/login";
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String resourceNotFoundHandler(ResourceNotFoundException ex, Model model) {
		log.warn("Resource not found: {}", ex.getMessage());
		model.addAttribute("errorMessage", ex.getMessage());
		return "404";
	}

	@ExceptionHandler(NoResourceFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String noResourceFoundHandler(NoResourceFoundException ex, Model model) {
		log.warn("Page not found: {}", ex.getResourcePath());
		model.addAttribute("errorMessage", "The page you are looking for does not exist or has been moved.");
		return "404";
	}
	
	@ExceptionHandler(Exception.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public String genericExceptionHandler(Exception ex) {
		log.error("Something went wrong", ex);
		return "500";
	}

}
