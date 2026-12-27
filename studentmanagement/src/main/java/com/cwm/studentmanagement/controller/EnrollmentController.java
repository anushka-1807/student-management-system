package com.cwm.studentmanagement.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cwm.studentmanagement.dto.EnrollmentDTO;
import com.cwm.studentmanagement.dto.EnrollmentSummaryDTO;
import com.cwm.studentmanagement.service.CourseService;
import com.cwm.studentmanagement.service.EnrollmentService;
import com.cwm.studentmanagement.service.StudentService;

import jakarta.validation.Valid;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

@Controller
@RequestMapping("/enrollments")
public class EnrollmentController {
	
	private static final Logger log = LoggerFactory.getLogger(EnrollmentController.class);
	
	private final CourseService courseService;
	private final StudentService studentService;
	private final EnrollmentService enrollmentService;
	
	public EnrollmentController(CourseService courseService,
			StudentService studentService,
			EnrollmentService enrollmentService) {
		this.courseService = courseService;
		this.studentService = studentService;
		this.enrollmentService = enrollmentService;
	}
	
	@GetMapping("/showEnroll")
	public String showEnroll(Model model) {
		log.info("Get /enrollments/showEnroll - showing enrollment page.");
		
		model.addAttribute("enrollmentDto", new EnrollmentDTO());
		model.addAttribute("courseList", courseService.getAllCourses());
		model.addAttribute("studentList", studentService.getAllStudents());
		return "enroll-course";
	}
	
	
	@GetMapping("/enrollmentList")
	public String enrollmentList(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "") String keyword,
			Model model,
			@RequestParam(value="message", required = false) String message) 
	{
		log.info("GET /enrollments/enrollmentList - page: {}, size: {}, keyword: {}", page, size, keyword);
		
		int safePage = Math.max(page, 0);
		int safeSize = Math.min(Math.max(size, 1), 50);
		Page<EnrollmentSummaryDTO> students = enrollmentService.getEnrolledStudents(safePage, safeSize, keyword);
		model.addAttribute("students", students);
		model.addAttribute("keyword", keyword);
		model.addAttribute("message", message);
		
		return "enrolled-students";
	}
	
	
	@PostMapping("/enrollCourse")
	public String enrollCourse(@Valid @ModelAttribute("enrollmentDto") EnrollmentDTO enrollmentDTO,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		
		log.info("Post /enrollments/enrollCourse - enrollment request received.");

		if(bindingResult.hasErrors()) {
			model.addAttribute("courseList", courseService.getAllCourses());
			model.addAttribute("studentList", studentService.getAllStudents());
			return "enroll-course";
		}
		
		enrollmentService.enrollStudentToCourses(enrollmentDTO);
		redirectAttributes.addAttribute("message", "Enrollment successfully!!");
		
		log.info("Post /enrollments/enrollCourse - Enrollment successfully.");
		
		return "redirect:/enrollments/enrollmentList";
	
	}
	
	@GetMapping("/getStudentEnrollmentDetails/{id}")
	public String getStudentEnrollmentDetails(@PathVariable Long id, Model model,
			@RequestParam(defaultValue = "enrollments") String source) {
		
		EnrollmentSummaryDTO enrollmentSummaryDTO 
					= enrollmentService.findEnrolledStudentCourseDetails(id);
		
		model.addAttribute("enrollmentSummaryDTO", enrollmentSummaryDTO);
		model.addAttribute("source", source);
		
		return "enrollment-details";
		
	}

	@PostMapping("/{studentId}/courses/{courseId}/unenroll")
	public String unenrollCourse(@PathVariable Long studentId,
			@PathVariable Long courseId,
			@RequestParam(defaultValue = "enrollments") String source,
			RedirectAttributes redirectAttributes) {

		boolean hasRemaining = enrollmentService.unenrollStudentFromCourse(studentId, courseId);
		redirectAttributes.addFlashAttribute("message", "Course removed from student enrollment.");

		if (!hasRemaining) {
			return "redirect:/enrollments/enrollmentList";
		}
		return "redirect:/enrollments/getStudentEnrollmentDetails/" + studentId + "?source=" + source;
	}
	
	
	
	
	
	
	
	

}
