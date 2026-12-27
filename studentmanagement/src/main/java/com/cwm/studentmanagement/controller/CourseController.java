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

import com.cwm.studentmanagement.dto.CourseDTO;
import com.cwm.studentmanagement.service.CourseService;
import jakarta.validation.Valid;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

@Controller
@RequestMapping("/course")
public class CourseController {
	
	private static final Logger log = LoggerFactory.getLogger(CourseController.class);
	
	private final CourseService courseService;
	
	CourseController(CourseService courseService) {
		this.courseService = courseService;
	}
	
	@GetMapping("/new")
	public String showCreateCourse(Model model) {
		log.info("GET /course/new - showing create course page");
		model.addAttribute("courseDto", new CourseDTO());
		return "add-course";
	}
	
	
	@GetMapping("/list")
	public String listCourses(@RequestParam(defaultValue = "0") int page,
							@RequestParam(defaultValue = "10") int size,
							@RequestParam(defaultValue = "") String keyword,
							@RequestParam(defaultValue = "active") String status,
							Model model,
							@RequestParam(value="message", required = false) String message) 
	{
		log.info("GET /course/list - page: {}, size: {}, keyword: {}, status: {}", page, size, keyword, status);
	
		int safePage = Math.max(page, 0);
		int safeSize = Math.min(Math.max(size, 1), 50);
		String normalizedStatus = normalizeStatus(status);
		Page<CourseDTO> courses = courseService.getCourses(safePage, safeSize, keyword, normalizedStatus);
		model.addAttribute("courses", courses);
		model.addAttribute("keyword", keyword);
		model.addAttribute("status", normalizedStatus);
		model.addAttribute("message", message);
		
		
		return "courses";
	}

	private String normalizeStatus(String status) {
		if ("inactive".equalsIgnoreCase(status)) return "inactive";
		if ("all".equalsIgnoreCase(status)) return "all";
		return "active";
	}
	

	@PostMapping
	public String createCourse(@Valid @ModelAttribute("courseDto") CourseDTO courseDTO,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		
		log.info("Post /course - create course request received.");
		
		if(bindingResult.hasErrors()) {
			log.error("Post /course - page return due to validation error.");
			return "add-course";
		}
		
		if(courseService.existsByCourseCode(courseDTO.getCourseCode())) {
			log.error("Post /course - Code must be unique.");
			
			bindingResult.rejectValue("courseCode", null, "Code must be unique");
			return "add-course";
		}
		
		courseService.createCourse(courseDTO);
		redirectAttributes.addAttribute("message", "Course is created successfully!!");
		
		log.info("Post /course - create course successfully created.");
		
		return "redirect:/course/list";
	}
	
	
	@GetMapping("/{id}")
	public String getCourseById(@PathVariable Long id, Model model) {
		CourseDTO course = courseService.getCourseById(id);
		model.addAttribute("course", course);
		
		return "view-course";
		
	}
	
	@GetMapping("/{id}/edit")
	public String editCourse(@PathVariable Long id, Model model) {
		CourseDTO course = courseService.getCourseById(id);
		model.addAttribute("courseDto", course);
		
		return "edit-course";
	}
	
	
	@PostMapping("/{id}/update")
	public String updateCourse(@PathVariable Long id, 
			@Valid @ModelAttribute("courseDto") CourseDTO courseDTO,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		
		log.info("POST /course/{}/update - update course request received", id);
		
		if(bindingResult.hasErrors()) {
			log.error("Post /{id}/update - page return due to validation error.");
			return "edit-course";
		}
		
		if(courseService.existsByCourseCodeAndIdNot(courseDTO.getCourseCode(), id)) {
			log.error("Post /{id}/update - Code must be unique.");
			
			bindingResult.rejectValue("courseCode", null, "Code must be unique");
			return "edit-course";
		}
		
		courseService.updateCourse(id, courseDTO);
		redirectAttributes.addAttribute("message", "Course is updated successfully!!");
		
		log.info("Post /{id}/update - updated course successfully.");
		
		return "redirect:/course/list";
		
	}

	@PostMapping("/{id}/toggle-status")
	public String toggleCourseStatus(@PathVariable Long id,
			@RequestParam(defaultValue = "list") String source,
			RedirectAttributes redirectAttributes) {

		CourseDTO updated = courseService.toggleCourseStatus(id);
		String stateLabel = updated.isActive() ? "activated" : "deactivated";
		redirectAttributes.addFlashAttribute("message", "Course " + stateLabel + " successfully!");

		if ("view".equalsIgnoreCase(source)) {
			return "redirect:/course/" + id;
		}
		return "redirect:/course/list";
	}
	
	
	
	
	
	
	
	
	
	
	
	

}
