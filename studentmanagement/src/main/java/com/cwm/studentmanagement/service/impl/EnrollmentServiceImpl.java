package com.cwm.studentmanagement.service.impl;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cwm.studentmanagement.dto.CourseDTO;
import com.cwm.studentmanagement.dto.EnrollmentDTO;
import com.cwm.studentmanagement.dto.EnrollmentSummaryDTO;
import com.cwm.studentmanagement.exception.ResourceNotFoundException;
import com.cwm.studentmanagement.model.Courses;
import com.cwm.studentmanagement.model.Enrollment;
import com.cwm.studentmanagement.model.Students;
import com.cwm.studentmanagement.repository.CourseRepository;
import com.cwm.studentmanagement.repository.EnrollmentRepository;
import com.cwm.studentmanagement.repository.StudentRepository;
import com.cwm.studentmanagement.service.EnrollmentService;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

@Service
@Transactional
public class EnrollmentServiceImpl implements EnrollmentService {
	private static final Logger log = LoggerFactory.getLogger(EnrollmentServiceImpl.class);
	
	private final EnrollmentRepository enrollmentRepository;
	private final StudentRepository studentRepository;
	private final CourseRepository courseRepository;
	private final ModelMapper mapper;
	
	EnrollmentServiceImpl(EnrollmentRepository enrollmentRepository,
			StudentRepository studentRepository,
			CourseRepository courseRepository,
			ModelMapper mapper) 
	{
		this.enrollmentRepository = enrollmentRepository;
		this.studentRepository = studentRepository;
		this.courseRepository = courseRepository;
		this.mapper = mapper;
	}
	

	@Override
	public void enrollStudentToCourses(EnrollmentDTO enrollmentDTO) {
		log.info("Enrolling student {} into {} course(s)", enrollmentDTO.getStudentId(), enrollmentDTO.getCourseIds().size());
		
		Students student = studentRepository.findById(enrollmentDTO.getStudentId())
				.orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + enrollmentDTO.getStudentId()));
		
		for (Long courseId : new LinkedHashSet<>(enrollmentDTO.getCourseIds())) {
			Courses course = courseRepository.findById(courseId)
					.orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
			
			if (enrollmentRepository.existsByStudentIdAndCourseId(enrollmentDTO.getStudentId(), courseId)) {
				continue;
			}
			
			Enrollment enrollment = new Enrollment();
			enrollment.setStudent(student);
			enrollment.setCourse(course);
			
			student.getEnrollments().add(enrollment);
			course.getEnrollments().add(enrollment);
			
			enrollmentRepository.save(enrollment);
		}
		
	}


	@Override
	public boolean unenrollStudentFromCourse(Long studentId, Long courseId) {
		log.info("Unenrolling student {} from course {}", studentId, courseId);

		long deleted = enrollmentRepository.deleteByStudentIdAndCourseId(studentId, courseId);
		if (deleted == 0) {
			throw new ResourceNotFoundException(
					"Enrollment not found for student id " + studentId + " and course id " + courseId);
		}
		return enrollmentRepository.countByStudentId(studentId) > 0;
	}

	@Override
	@Transactional(readOnly = true)
	public Page<EnrollmentSummaryDTO> getEnrolledStudents(int page, int size, String keyword) {
		log.info("Fetching enrolled students page: {}, size: {}, keyword: {}", page, size, keyword);

		String normalizedKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
		PageRequest pageRequest = PageRequest.of(page, size);
		Page<Long> idPage = studentRepository.findEnrolledStudentIds(normalizedKeyword, pageRequest);
		if (idPage.isEmpty()) {
			return Page.empty(pageRequest);
		}

		List<EnrollmentSummaryDTO> summaries = loadSummariesInOrder(idPage.getContent());
		return new PageImpl<>(summaries, pageRequest, idPage.getTotalElements());
	}


	@Override
	@Transactional(readOnly = true)
	public EnrollmentSummaryDTO findEnrolledStudentCourseDetails(Long studentId) {
		return studentRepository.findEnrolledStudentCourseDetails(studentId)
				.map(student -> {
					EnrollmentSummaryDTO dto = toSummaryDTO(student);
					List<CourseDTO> courseList = student.getEnrollments().stream()
							.map(Enrollment::getCourse)
							.map(course -> mapper.map(course, CourseDTO.class))
							.collect(Collectors.toList());
					dto.setCourseList(courseList);
					return dto;
				})
				.orElseThrow(() -> new ResourceNotFoundException("Enrollment details not found for student id: " + studentId));
	}


	@Override
	@Transactional(readOnly = true)
	public List<EnrollmentSummaryDTO> getRecentlyEnrolledStudents() {
		log.info("Fetching recently enrolled students");

		List<Long> studentIds = studentRepository.findRecentlyEnrolledStudentIds(PageRequest.of(0, 5));
		if (studentIds.isEmpty()) {
			return Collections.emptyList();
		}

		return loadSummariesInOrder(studentIds);
	}

	private List<EnrollmentSummaryDTO> loadSummariesInOrder(List<Long> studentIds) {
		Map<Long, Students> studentsById = studentRepository.findByIdsWithEnrollments(studentIds).stream()
				.collect(Collectors.toMap(Students::getId, Function.identity()));

		return studentIds.stream()
				.map(studentsById::get)
				.filter(Objects::nonNull)
				.map(this::toSummaryDTO)
				.collect(Collectors.toList());
	}

	private EnrollmentSummaryDTO toSummaryDTO(Students student) {
		EnrollmentSummaryDTO dto = new EnrollmentSummaryDTO();
		dto.setStudentId(student.getId());
		dto.setStudentName(student.getFirstName() + " " + student.getLastName());
		dto.setEmail(student.getEmail());
		dto.setCourseCount(student.getEnrollments().size());

		BigDecimal totalFee = student.getEnrollments().stream()
				.map(enrollment -> enrollment.getCourse().getFee())
				.filter(Objects::nonNull)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		dto.setTotalFee(totalFee);

		return dto;
	}

}
