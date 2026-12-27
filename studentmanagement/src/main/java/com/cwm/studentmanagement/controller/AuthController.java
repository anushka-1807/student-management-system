package com.cwm.studentmanagement.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

@Controller
public class AuthController {

	@GetMapping("/")
	public String root(Authentication authentication) {
		if (authentication != null
				&& authentication.isAuthenticated()
				&& !(authentication instanceof AnonymousAuthenticationToken)) {
			boolean isStudent = authentication.getAuthorities().stream()
					.anyMatch(a -> "ROLE_STUDENT".equals(a.getAuthority()));
			return isStudent ? "redirect:/student/dashboard" : "redirect:/dashboard";
		}
		return "redirect:/login";
	}
	
	@GetMapping("/login")
	public String login() {
		return "login";
	}

	@GetMapping("/403")
	public String accessDenied() {
		return "403";
	}

}
