package com.cwm.studentmanagement.service.impl;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cwm.studentmanagement.dto.DashboardStatsDTO;
import com.cwm.studentmanagement.repository.CourseRepository;
import com.cwm.studentmanagement.repository.EnrollmentRepository;
import com.cwm.studentmanagement.repository.StudentRepository;
import com.cwm.studentmanagement.service.DashboardService;


@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

	private final EnrollmentRepository enrollmentRepository;
	private final StudentRepository studentRepository;
	private final CourseRepository courseRepository;
	
	DashboardServiceImpl(EnrollmentRepository enrollmentRepository,
			StudentRepository studentRepository,
			CourseRepository courseRepository) 
	{
		this.enrollmentRepository = enrollmentRepository;
		this.studentRepository = studentRepository;
		this.courseRepository = courseRepository;
	}
	
	@Override
	public DashboardStatsDTO getDashboardStats() {
		long totalStudents = studentRepository.countByActiveTrue();
		long totalCourses = courseRepository.countByActiveTrue();
		String topPerformingCourse = getTopPerformingCourse();
		
		YearMonth currentMonth = YearMonth.now();
		LocalDateTime startDate = currentMonth.atDay(1).atStartOfDay();
		LocalDateTime endDate = currentMonth.atEndOfMonth().atTime(LocalTime.MAX);
		
		long studentEnrolledThisMonth = enrollmentRepository.countDistinctStudentByEnrollDateBetween(startDate, endDate);
		
		DashboardStatsDTO dashboardStatsDTO = new DashboardStatsDTO();
		dashboardStatsDTO.setTotalStudents(totalStudents);
		dashboardStatsDTO.setTotalCourses(totalCourses);
		dashboardStatsDTO.setTopPerformingCourse(topPerformingCourse);
		dashboardStatsDTO.setStudentsEnrolledThisMonth(studentEnrolledThisMonth);
		
		return dashboardStatsDTO;
	}
	
	private String getTopPerformingCourse() {
		return enrollmentRepository.findTopCourseNames(PageRequest.of(0, 1))
				.stream()
				.findFirst()
				.orElse("N/A");
	}

}
