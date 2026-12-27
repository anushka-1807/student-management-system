package com.cwm.studentmanagement.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.cwm.studentmanagement.exception.ResourceNotFoundException;

@RestControllerAdvice(basePackages = "com.cwm.studentmanagement.api")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleNotFound(ResourceNotFoundException ex) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(ApiErrorResponse.of(404, "Not Found", ex.getMessage()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
		Map<String, String> fieldErrors = new LinkedHashMap<>();
		for (FieldError error : ex.getBindingResult().getFieldErrors()) {
			fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
		}
		return ResponseEntity.badRequest()
				.body(ApiErrorResponse.validation("Validation failed", fieldErrors));
	}

	@ExceptionHandler({IllegalStateException.class, DataIntegrityViolationException.class})
	public ResponseEntity<ApiErrorResponse> handleConflict(Exception ex) {
		log.warn("API conflict error: {}", ex.getMessage());
		String message = ex instanceof IllegalStateException ? ex.getMessage() : "Resource conflict or duplicate value";
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(ApiErrorResponse.of(409, "Conflict", message));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleGeneric(Exception ex) {
		log.error("Unhandled API error", ex);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(ApiErrorResponse.of(500, "Internal Server Error", "An unexpected error occurred"));
	}

}
