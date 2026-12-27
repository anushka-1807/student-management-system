package com.cwm.studentmanagement.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.cwm.studentmanagement.dto.CourseDTO;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

public interface CourseService {
	
	CourseDTO createCourse(CourseDTO courseDTO);
	
	boolean existsByCourseCode(String code);
	
	boolean existsByCourseCodeAndIdNot(String code, Long id);
	
	Page<CourseDTO> getCourses(int page, int size, String keyword, String status);
	
	CourseDTO getCourseById(Long id);
	
	CourseDTO updateCourse(Long id, CourseDTO courseDTO);

	CourseDTO toggleCourseStatus(Long id);
	
	List<CourseDTO> getAllCourses();

}
