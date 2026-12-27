package com.cwm.studentmanagement.api;

import java.time.Instant;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiErrorResponse(
		Instant timestamp,
		int status,
		String error,
		String message,
		Map<String, String> fieldErrors
) {
	public static ApiErrorResponse of(int status, String error, String message) {
		return new ApiErrorResponse(Instant.now(), status, error, message, null);
	}

	public static ApiErrorResponse validation(String message, Map<String, String> fieldErrors) {
		return new ApiErrorResponse(Instant.now(), 400, "Bad Request", message, fieldErrors);
	}
}
