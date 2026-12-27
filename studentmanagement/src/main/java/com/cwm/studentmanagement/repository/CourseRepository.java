package com.cwm.studentmanagement.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cwm.studentmanagement.model.Courses;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

public interface CourseRepository extends JpaRepository<Courses, Long> {

	boolean existsByCourseCodeIgnoreCase(String code);
	
	boolean existsByCourseCodeIgnoreCaseAndIdNot(String code, Long id);
	
	Page<Courses> findByActiveTrue(Pageable pageable);
	
	List<Courses> findByActiveTrue(Sort sort);

	long countByActiveTrue();

	@Query("""
			select c from Courses c
			where (:active is null or c.active = :active)
			  and (
			      :keyword is null
			      or lower(c.courseName) like lower(concat('%', :keyword, '%'))
			      or lower(c.courseCode) like lower(concat('%', :keyword, '%'))
			  )
			""")
	Page<Courses> searchCourses(@Param("keyword") String keyword,
			@Param("active") Boolean active,
			Pageable pageable);
}
