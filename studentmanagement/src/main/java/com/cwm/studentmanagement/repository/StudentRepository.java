package com.cwm.studentmanagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cwm.studentmanagement.model.Students;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

public interface StudentRepository extends JpaRepository<Students, Long> {
	
	boolean existsByEmailIgnoreCase(String email);

	Optional<Students> findByEmailIgnoreCase(String email);
	
	boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
	
	Page<Students> findByActiveTrue(Pageable pageable);
	
	List<Students> findByActiveTrue();

	long countByActiveTrue();

	@Query("""
			select s from Students s
			where (:active is null or s.active = :active)
			  and (
			      :keyword is null
			      or lower(s.firstName) like lower(concat('%', :keyword, '%'))
			      or lower(s.lastName) like lower(concat('%', :keyword, '%'))
			      or lower(concat(s.firstName, ' ', s.lastName)) like lower(concat('%', :keyword, '%'))
			      or lower(s.email) like lower(concat('%', :keyword, '%'))
			  )
			""")
	Page<Students> searchStudents(@Param("keyword") String keyword,
			@Param("active") Boolean active,
			Pageable pageable);

	@Query(value = """
			select distinct s.id
			from Students s
			join s.enrollments e
			where (
				:keyword is null
				or lower(s.firstName) like lower(concat('%', :keyword, '%'))
				or lower(s.lastName) like lower(concat('%', :keyword, '%'))
				or lower(concat(s.firstName, ' ', s.lastName)) like lower(concat('%', :keyword, '%'))
				or lower(s.email) like lower(concat('%', :keyword, '%'))
			)
			order by s.id desc
			""",
		countQuery = """
			select count(distinct s.id)
			from Students s
			join s.enrollments e
			where (
				:keyword is null
				or lower(s.firstName) like lower(concat('%', :keyword, '%'))
				or lower(s.lastName) like lower(concat('%', :keyword, '%'))
				or lower(concat(s.firstName, ' ', s.lastName)) like lower(concat('%', :keyword, '%'))
				or lower(s.email) like lower(concat('%', :keyword, '%'))
			)
			""")
	Page<Long> findEnrolledStudentIds(@Param("keyword") String keyword, Pageable pageable);

	@Query("""
			select s.id
			from Students s
			join s.enrollments e
			group by s.id
			order by max(e.enrolledDate) desc, s.id desc
			""")
	List<Long> findRecentlyEnrolledStudentIds(Pageable pageable);

	@Query("""
			select distinct s
			from Students s
			join fetch s.enrollments e
			join fetch e.course c
			where s.id in :ids
			""")
	List<Students> findByIdsWithEnrollments(@Param("ids") List<Long> ids);

	@Query("""
			select distinct s
			from Students s
			join fetch s.enrollments e
			join fetch e.course c
			where s.id = :id
			""")
	Optional<Students> findEnrolledStudentCourseDetails(@Param("id") Long id);

}
