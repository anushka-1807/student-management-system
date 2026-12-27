package com.cwm.studentmanagement.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.cwm.studentmanagement.service.DashboardService;
import com.cwm.studentmanagement.service.EnrollmentService;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

@Controller
public class DashboardController {
	
	private static final Logger log = LoggerFactory.getLogger(DashboardController.class);
	
	private final EnrollmentService enrollmentService;
	private final DashboardService dashboardService;
	
	public DashboardController(EnrollmentService enrollmentService,
			DashboardService dashboardService) {
		this.enrollmentService = enrollmentService;
		this.dashboardService = dashboardService;
	}
	
	
	@GetMapping("/dashboard")
	public String dashboard(Model model) {
		log.info("GET /dashboard - loading analytics dashboard");
		model.addAttribute("dashboardStats", dashboardService.getDashboardStats());
		model.addAttribute("students", enrollmentService.getRecentlyEnrolledStudents());
		return "dashboard";
	}

}
