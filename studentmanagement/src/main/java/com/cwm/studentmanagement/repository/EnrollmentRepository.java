package com.cwm.studentmanagement.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cwm.studentmanagement.model.Enrollment;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
	
	boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

	long deleteByStudentIdAndCourseId(Long studentId, Long courseId);

	long countByStudentId(Long studentId);
	
	
	@Query("""
			select count(distinct e.student.id) from 
			Enrollment e 
			where e.enrolledDate between :startDate and :endDate
			""")
	long countDistinctStudentByEnrollDateBetween(@Param("startDate") LocalDateTime startDate, 
						@Param("endDate") LocalDateTime endDate);

	@Query("""
			select e.course.courseName
			from Enrollment e
			group by e.course.id, e.course.courseName
			order by count(e) desc
			""")
	List<String> findTopCourseNames(Pageable pageable);

}
