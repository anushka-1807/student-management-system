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
import com.cwm.studentmanagement.dto.StudentDTO;
import com.cwm.studentmanagement.service.StudentService;

import jakarta.validation.Valid;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

@Controller
@RequestMapping("/students")
public class StudentController {
	
	private static final Logger log = LoggerFactory.getLogger(StudentController.class);
	
	private final StudentService studentService;
	
	public StudentController(StudentService studentService) {
		this.studentService = studentService;
	}
	
	@GetMapping("/new")
	public String showCreateStudent(Model model) {
		log.info("Get /new - showing create student page");
		
		model.addAttribute("studentDto", new StudentDTO());
		return "add-student";
	}
	
	@GetMapping("/list")
	public String listStudent(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "") String keyword,
			@RequestParam(defaultValue = "active") String status,
			Model model,
			@RequestParam(value="message", required = false) String message) 
	{
		log.info("GET /students/list - page: {}, size: {}, keyword: {}, status: {}", page, size, keyword, status);
		
		int safePage = Math.max(page, 0);
		int safeSize = Math.min(Math.max(size, 1), 50);
		String normalizedStatus = normalizeStatus(status);
		Page<StudentDTO> students = studentService.getStudents(safePage, safeSize, keyword, normalizedStatus);
		model.addAttribute("students", students);
		model.addAttribute("keyword", keyword);
		model.addAttribute("status", normalizedStatus);
		model.addAttribute("message", message);
		
		return "students";
	}

	private String normalizeStatus(String status) {
		if ("inactive".equalsIgnoreCase(status)) return "inactive";
		if ("all".equalsIgnoreCase(status)) return "all";
		return "active";
	}
	
	@PostMapping("/save")
	public String createStudent(@Valid @ModelAttribute("studentDto") StudentDTO studentDTO,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		
		log.info("Post /save - create student request received");
		
		if(bindingResult.hasErrors()) {
			return "add-student";
		}
		
		if(studentService.existsByEmailIgnoreCase(studentDTO.getEmail())) {
			log.error("Post /save - email must be unique.");
			
			bindingResult.rejectValue("email", null, "email must be unique");
			
			return "add-student";
		}
		
		
		studentService.createStudent(studentDTO);
		redirectAttributes.addAttribute("message", "Student is added successfully!!");
		
		return "redirect:/students/list";
		
	}
	
	@GetMapping("/{id}")
	public String getStudentById(@PathVariable Long id, Model model) {
		StudentDTO student = studentService.getStudentById(id);
		model.addAttribute("student", student);
		
		return "view-student";
		
	}
	
	
	@GetMapping("/{id}/edit")
	public String editStudent(@PathVariable Long id, Model model) {
		StudentDTO student = studentService.getStudentById(id);
		model.addAttribute("studentDto", student);
		
		return "edit-student";
		
	}
	
	@PostMapping("/{id}/update")
	public String updateStudent(@PathVariable Long id, 
			@Valid @ModelAttribute("studentDto") StudentDTO studentDTO,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		
		log.info("Post /update - update student request received");
		
		if(bindingResult.hasErrors()) {
			return "edit-student";
		}
		
		if(studentService.existsByEmailIgnoreCaseAndIdNot(studentDTO.getEmail(), id)) {
			log.error("Post /update - email must be unique.");
			
			bindingResult.rejectValue("email", null, "email must be unique");
			
			return "edit-student";
		}
		
		
		studentService.updateStudent(id, studentDTO);
		redirectAttributes.addAttribute("message", "Student is updated successfully!!");
		
		return "redirect:/students/list";
		
		
	}

	@PostMapping("/{id}/toggle-status")
	public String toggleStudentStatus(@PathVariable Long id,
			@RequestParam(defaultValue = "list") String source,
			RedirectAttributes redirectAttributes) {

		StudentDTO updated = studentService.toggleStudentStatus(id);
		String stateLabel = updated.isActive() ? "activated" : "deactivated";
		redirectAttributes.addFlashAttribute("message", "Student " + stateLabel + " successfully!");

		if ("view".equalsIgnoreCase(source)) {
			return "redirect:/students/" + id;
		}
		return "redirect:/students/list";
	}
	
	
	
	
	
	
	
	
	

}
