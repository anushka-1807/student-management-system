package com.cwm.studentmanagement.api;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cwm.studentmanagement.dto.EnrollmentDTO;
import com.cwm.studentmanagement.dto.EnrollmentSummaryDTO;
import com.cwm.studentmanagement.service.EnrollmentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/enrollments")
@Tag(name = "Enrollments", description = "Admin APIs for student course enrollments and tuition breakdowns")
public class EnrollmentApiController {

	private final EnrollmentService enrollmentService;

	public EnrollmentApiController(EnrollmentService enrollmentService) {
		this.enrollmentService = enrollmentService;
	}

	@GetMapping
	@Operation(summary = "List enrolled students")
	public Page<EnrollmentSummaryDTO> listEnrolledStudents(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@Parameter(description = "Search by student name or email") @RequestParam(defaultValue = "") String keyword) {
		int safePage = Math.max(page, 0);
		int safeSize = Math.min(Math.max(size, 1), 50);
		return enrollmentService.getEnrolledStudents(safePage, safeSize, keyword);
	}

	@GetMapping("/students/{studentId}")
	@Operation(summary = "Get student enrollment and fee breakdown")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Enrollment details found"),
			@ApiResponse(responseCode = "404", description = "No enrollments found for student")
	})
	public EnrollmentSummaryDTO getStudentEnrollmentDetails(@PathVariable Long studentId) {
		return enrollmentService.findEnrolledStudentCourseDetails(studentId);
	}

	@PostMapping
	@Operation(summary = "Enroll a student into one or more courses")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Student enrolled"),
			@ApiResponse(responseCode = "400", description = "Validation error"),
			@ApiResponse(responseCode = "404", description = "Student or course not found")
	})
	public ResponseEntity<EnrollmentSummaryDTO> enrollStudent(@Valid @RequestBody EnrollmentDTO enrollmentDTO) {
		enrollmentService.enrollStudentToCourses(enrollmentDTO);
		EnrollmentSummaryDTO summary = enrollmentService.findEnrolledStudentCourseDetails(enrollmentDTO.getStudentId());
		return ResponseEntity.status(HttpStatus.CREATED).body(summary);
	}

	@DeleteMapping("/students/{studentId}/courses/{courseId}")
	@Operation(summary = "Unenroll a student from a course")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Student unenrolled"),
			@ApiResponse(responseCode = "404", description = "Enrollment not found")
	})
	public ResponseEntity<Void> unenrollStudent(@PathVariable Long studentId, @PathVariable Long courseId) {
		enrollmentService.unenrollStudentFromCourse(studentId, courseId);
		return ResponseEntity.noContent().build();
	}

}
