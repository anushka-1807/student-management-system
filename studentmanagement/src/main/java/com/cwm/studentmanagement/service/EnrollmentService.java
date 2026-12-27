package com.cwm.studentmanagement.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.cwm.studentmanagement.dto.EnrollmentDTO;
import com.cwm.studentmanagement.dto.EnrollmentSummaryDTO;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

public interface EnrollmentService {
	
	void enrollStudentToCourses(EnrollmentDTO enrollmentDTO);

	boolean unenrollStudentFromCourse(Long studentId, Long courseId);
	
	Page<EnrollmentSummaryDTO> getEnrolledStudents(int page, int size, String keyword);
	
	EnrollmentSummaryDTO findEnrolledStudentCourseDetails(Long studentId);
	
	List<EnrollmentSummaryDTO> getRecentlyEnrolledStudents();

}
