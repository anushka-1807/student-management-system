package com.cwm.studentmanagement.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cwm.studentmanagement.dto.DashboardStatsDTO;
import com.cwm.studentmanagement.service.DashboardService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/dashboard")
@Tag(name = "Dashboard", description = "Analytics summary metrics (ADMIN)")
public class DashboardApiController {

	private final DashboardService dashboardService;

	public DashboardApiController(DashboardService dashboardService) {
		this.dashboardService = dashboardService;
	}

	@GetMapping("/stats")
	@Operation(summary = "Get dashboard analytics summary")
	public DashboardStatsDTO getStats() {
		return dashboardService.getDashboardStats();
	}

}
