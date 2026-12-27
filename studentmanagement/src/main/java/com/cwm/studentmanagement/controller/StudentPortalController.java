package com.cwm.studentmanagement.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cwm.studentmanagement.dto.CourseDTO;
import com.cwm.studentmanagement.dto.StudentProfileUpdateDTO;
import com.cwm.studentmanagement.exception.ResourceNotFoundException;
import com.cwm.studentmanagement.model.Courses;
import com.cwm.studentmanagement.model.Enrollment;
import com.cwm.studentmanagement.model.Students;
import com.cwm.studentmanagement.model.Users;
import com.cwm.studentmanagement.repository.StudentRepository;
import com.cwm.studentmanagement.repository.UsersRepository;
import com.cwm.studentmanagement.service.CourseService;

import jakarta.validation.Valid;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

@Controller
@RequestMapping("/student")
public class StudentPortalController {

	private static final Logger log = LoggerFactory.getLogger(StudentPortalController.class);

	private final UsersRepository usersRepository;
	private final StudentRepository studentRepository;
	private final CourseService courseService;

	public StudentPortalController(UsersRepository usersRepository,
			StudentRepository studentRepository,
			CourseService courseService) {
		this.usersRepository = usersRepository;
		this.studentRepository = studentRepository;
		this.courseService = courseService;
	}

	@GetMapping("/dashboard")
	@Transactional(readOnly = true)
	public String dashboard(Authentication authentication, Model model) {
		Students student = getCurrentStudent(authentication);
		log.info("GET /student/dashboard - studentId: {}", student.getId());

		List<Courses> enrolledCourses = student.getEnrollments().stream()
				.map(Enrollment::getCourse)
				.toList();

		BigDecimal totalFee = enrolledCourses.stream()
				.map(Courses::getFee)
				.filter(Objects::nonNull)
				.reduce(BigDecimal.ZERO, BigDecimal::add);

		model.addAttribute("student", student);
		model.addAttribute("enrolledCourses", enrolledCourses);
		model.addAttribute("courseCount", enrolledCourses.size());
		model.addAttribute("totalFee", totalFee);
		return "student/dashboard";
	}

	@GetMapping("/courses")
	@Transactional(readOnly = true)
	public String courses(Authentication authentication, Model model) {
		Students student = getCurrentStudent(authentication);
		log.info("GET /student/courses - studentId: {}", student.getId());

		Set<Long> enrolledCourseIds = student.getEnrollments().stream()
				.map(e -> e.getCourse().getId())
				.collect(Collectors.toSet());

		List<CourseDTO> allCourses = courseService.getAllCourses();

		model.addAttribute("student", student);
		model.addAttribute("courses", allCourses);
		model.addAttribute("enrolledCourseIds", enrolledCourseIds);
		return "student/courses";
	}

	@GetMapping("/profile")
	@Transactional(readOnly = true)
	public String profile(Authentication authentication, Model model) {
		Students student = getCurrentStudent(authentication);
		log.info("GET /student/profile - studentId: {}", student.getId());

		StudentProfileUpdateDTO profileDto = new StudentProfileUpdateDTO();
		profileDto.setPhoneNumber(student.getPhoneNumber());
		profileDto.setAddress(student.getAddress());

		model.addAttribute("student", student);
		model.addAttribute("profileDto", profileDto);
		return "student/profile";
	}

	@PostMapping("/profile")
	@Transactional
	public String updateProfile(Authentication authentication,
			@Valid @ModelAttribute("profileDto") StudentProfileUpdateDTO profileDto,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		Students student = getCurrentStudent(authentication);
		log.info("POST /student/profile - studentId: {}", student.getId());

		if (bindingResult.hasErrors()) {
			model.addAttribute("student", student);
			return "student/profile";
		}

		// Explicitly update only allowed self-service fields to prevent mass assignment
		student.setPhoneNumber(profileDto.getPhoneNumber());
		student.setAddress(profileDto.getAddress());
		studentRepository.save(student);

		redirectAttributes.addFlashAttribute("message", "Your contact details have been updated.");
		return "redirect:/student/profile";
	}

	private Students getCurrentStudent(Authentication authentication) {
		Users user = usersRepository.findByUsername(authentication.getName())
				.orElseThrow(() -> new ResourceNotFoundException("User account not found"));
		if (user.getStudent() == null) {
			throw new ResourceNotFoundException("No student profile is linked to this account.");
		}
		return user.getStudent();
	}

}
