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

import com.cwm.studentmanagement.dto.StudentDTO;
import com.cwm.studentmanagement.service.StudentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/students")
@Tag(name = "Students", description = "Admin APIs for managing students")
public class StudentApiController {

	private final StudentService studentService;

	public StudentApiController(StudentService studentService) {
		this.studentService = studentService;
	}

	@GetMapping
	@Operation(summary = "List students", description = "Paginated student list with keyword search and status filter (active, inactive, all)")
	public Page<StudentDTO> listStudents(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@Parameter(description = "Search by name or email") @RequestParam(defaultValue = "") String keyword,
			@Parameter(description = "active | inactive | all") @RequestParam(defaultValue = "active") String status) {
		int safePage = Math.max(page, 0);
		int safeSize = Math.min(Math.max(size, 1), 50);
		return studentService.getStudents(safePage, safeSize, keyword, status);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get student by ID")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Student found"),
			@ApiResponse(responseCode = "404", description = "Student not found")
	})
	public StudentDTO getStudent(@PathVariable Long id) {
		return studentService.getStudentById(id);
	}

	@PostMapping
	@Operation(summary = "Create a student")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Student created"),
			@ApiResponse(responseCode = "400", description = "Validation error"),
			@ApiResponse(responseCode = "409", description = "Email already exists")
	})
	public ResponseEntity<StudentDTO> createStudent(@Valid @RequestBody StudentDTO studentDTO) {
		if (studentService.existsByEmailIgnoreCase(studentDTO.getEmail())) {
			throw new IllegalStateException("Email must be unique");
		}
		studentDTO.setId(null);
		return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudent(studentDTO));
	}

	@PutMapping("/{id}")
	@Operation(summary = "Update a student")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Student updated"),
			@ApiResponse(responseCode = "400", description = "Validation error"),
			@ApiResponse(responseCode = "404", description = "Student not found"),
			@ApiResponse(responseCode = "409", description = "Email already exists")
	})
	public StudentDTO updateStudent(@PathVariable Long id, @Valid @RequestBody StudentDTO studentDTO) {
		if (studentService.existsByEmailIgnoreCaseAndIdNot(studentDTO.getEmail(), id)) {
			throw new IllegalStateException("Email must be unique");
		}
		studentDTO.setId(id);
		return studentService.updateStudent(id, studentDTO);
	}

	@PatchMapping("/{id}/toggle-status")
	@Operation(summary = "Deactivate or reactivate a student")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Student status toggled"),
			@ApiResponse(responseCode = "404", description = "Student not found")
	})
	public StudentDTO toggleStatus(@PathVariable Long id) {
		return studentService.toggleStudentStatus(id);
	}

}
