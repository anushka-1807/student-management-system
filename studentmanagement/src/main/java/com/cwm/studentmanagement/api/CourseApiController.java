package com.cwm.studentmanagement.api;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cwm.studentmanagement.dto.CourseDTO;
import com.cwm.studentmanagement.service.CourseService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/courses")
@Tag(name = "Courses", description = "Course catalog APIs (read access for ADMIN and STUDENT; write access for ADMIN)")
public class CourseApiController {

	private final CourseService courseService;

	public CourseApiController(CourseService courseService) {
		this.courseService = courseService;
	}

	@GetMapping
	@Operation(summary = "List courses", description = "Paginated course catalog with keyword search and status filter")
	public Page<CourseDTO> listCourses(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@Parameter(description = "Search by course name or code") @RequestParam(defaultValue = "") String keyword,
			@Parameter(description = "active | inactive | all") @RequestParam(defaultValue = "active") String status) {
		int safePage = Math.max(page, 0);
		int safeSize = Math.min(Math.max(size, 1), 50);
		return courseService.getCourses(safePage, safeSize, keyword, status);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get course by ID")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Course found"),
			@ApiResponse(responseCode = "404", description = "Course not found")
	})
	public CourseDTO getCourse(@PathVariable Long id) {
		return courseService.getCourseById(id);
	}

	@PostMapping
	@Operation(summary = "Create a course (ADMIN)")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Course created"),
			@ApiResponse(responseCode = "400", description = "Validation error"),
			@ApiResponse(responseCode = "409", description = "Course code already exists")
	})
	public ResponseEntity<CourseDTO> createCourse(@Valid @RequestBody CourseDTO courseDTO) {
		if (courseService.existsByCourseCode(courseDTO.getCourseCode())) {
			throw new IllegalStateException("Course code must be unique");
		}
		courseDTO.setId(null);
		return ResponseEntity.status(HttpStatus.CREATED).body(courseService.createCourse(courseDTO));
	}

	@PutMapping("/{id}")
	@Operation(summary = "Update a course (ADMIN)")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Course updated"),
			@ApiResponse(responseCode = "400", description = "Validation error"),
			@ApiResponse(responseCode = "404", description = "Course not found"),
			@ApiResponse(responseCode = "409", description = "Course code already exists")
	})
	public CourseDTO updateCourse(@PathVariable Long id, @Valid @RequestBody CourseDTO courseDTO) {
		if (courseService.existsByCourseCodeAndIdNot(courseDTO.getCourseCode(), id)) {
			throw new IllegalStateException("Course code must be unique");
		}
		courseDTO.setId(id);
		return courseService.updateCourse(id, courseDTO);
	}

	@PatchMapping("/{id}/toggle-status")
	@Operation(summary = "Deactivate or reactivate a course (ADMIN)")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Course status toggled"),
			@ApiResponse(responseCode = "404", description = "Course not found")
	})
	public CourseDTO toggleStatus(@PathVariable Long id) {
		return courseService.toggleCourseStatus(id);
	}

}
