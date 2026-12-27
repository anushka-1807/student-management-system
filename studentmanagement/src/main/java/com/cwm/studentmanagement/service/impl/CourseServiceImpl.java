package com.cwm.studentmanagement.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cwm.studentmanagement.dto.CourseDTO;
import com.cwm.studentmanagement.exception.ResourceNotFoundException;
import com.cwm.studentmanagement.model.Courses;
import com.cwm.studentmanagement.repository.CourseRepository;
import com.cwm.studentmanagement.service.CourseService;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

@Service
@Transactional
public class CourseServiceImpl implements CourseService {
	
	private static final Logger log = LoggerFactory.getLogger(CourseServiceImpl.class);

	private final CourseRepository courseRepository;
	private final ModelMapper mapper;
	
	CourseServiceImpl(CourseRepository courseRepository, ModelMapper mapper) {
		this.courseRepository = courseRepository;
		this.mapper = mapper;
	}
	
	@Override
	public CourseDTO createCourse(CourseDTO courseDTO) {
		log.info("creating course with code: {}", courseDTO.getCourseCode());
		
		Courses courses = mapper.map(courseDTO, Courses.class);
		courseRepository.save(courses);
		return mapper.map(courses, CourseDTO.class);
	}

	@Override
	public boolean existsByCourseCode(String code) {
		log.info("checking if code exists: {}", code);
		
		return courseRepository.existsByCourseCodeIgnoreCase(code);
	}

	@Override
	@Transactional(readOnly = true)
	public Page<CourseDTO> getCourses(int page, int size, String keyword, String status) {
		log.info("Fetching courses page: {}, size: {}, keyword: {}, status: {}", page, size, keyword, status);

		String normalizedKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
		Boolean activeFilter = parseStatusFilter(status);

		PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Direction.DESC, "id"));
		return courseRepository.searchCourses(normalizedKeyword, activeFilter, pageRequest)
				.map(course -> mapper.map(course, CourseDTO.class));
	}

	private Boolean parseStatusFilter(String status) {
		if ("inactive".equalsIgnoreCase(status)) {
			return Boolean.FALSE;
		}
		if ("all".equalsIgnoreCase(status)) {
			return null;
		}
		return Boolean.TRUE;
	}

	@Override
	@Transactional(readOnly = true)
	public CourseDTO getCourseById(Long id) {
		Courses course = courseRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
	
		return mapper.map(course, CourseDTO.class);
	}

	@Override
	public CourseDTO updateCourse(Long id, CourseDTO courseDTO) {
		Courses course = courseRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
		
		mapper.map(courseDTO, course);
		
		Courses updated = courseRepository.save(course);
		
		return mapper.map(updated, CourseDTO.class);
	}

	@Override
	public CourseDTO toggleCourseStatus(Long id) {
		Courses course = courseRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));

		course.setActive(!course.isActive());
		Courses updated = courseRepository.save(course);
		return mapper.map(updated, CourseDTO.class);
	}

	@Override
	public boolean existsByCourseCodeAndIdNot(String code, Long id) {
		
		log.info("code from update page: {}, id: {}", code, id);
		return courseRepository.existsByCourseCodeIgnoreCaseAndIdNot(code, id);
	}

	@Override
	@Transactional(readOnly = true)
	public List<CourseDTO> getAllCourses() {
		return courseRepository.findByActiveTrue(Sort.by("courseName")).stream()
				.map(course -> mapper.map(course, CourseDTO.class))
				.collect(Collectors.toList());
	}



	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}
