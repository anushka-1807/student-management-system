package com.cwm.studentmanagement.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import com.cwm.studentmanagement.dto.EnrollmentDTO;
import com.cwm.studentmanagement.dto.EnrollmentSummaryDTO;
import com.cwm.studentmanagement.exception.ResourceNotFoundException;
import com.cwm.studentmanagement.model.Courses;
import com.cwm.studentmanagement.model.Enrollment;
import com.cwm.studentmanagement.model.Students;
import com.cwm.studentmanagement.repository.CourseRepository;
import com.cwm.studentmanagement.repository.EnrollmentRepository;
import com.cwm.studentmanagement.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceImplTest {

	@Mock
	private EnrollmentRepository enrollmentRepository;
	@Mock
	private StudentRepository studentRepository;
	@Mock
	private CourseRepository courseRepository;

	private EnrollmentServiceImpl enrollmentService;

	@BeforeEach
	void setUp() {
		enrollmentService = new EnrollmentServiceImpl(
				enrollmentRepository, studentRepository, courseRepository, new ModelMapper());
	}

	@Test
	void enrollStudentToCourses_deduplicatesCourseIdsAndSkipsExisting() {
		Students student = new Students();
		student.setId(1L);

		Courses c1 = new Courses();
		c1.setId(10L);
		Courses c2 = new Courses();
		c2.setId(20L);

		when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
		when(courseRepository.findById(10L)).thenReturn(Optional.of(c1));
		when(courseRepository.findById(20L)).thenReturn(Optional.of(c2));
		when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 10L)).thenReturn(false);
		when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 20L)).thenReturn(true);

		EnrollmentDTO dto = new EnrollmentDTO();
		dto.setStudentId(1L);
		dto.setCourseIds(List.of(10L, 10L, 20L));

		enrollmentService.enrollStudentToCourses(dto);

		verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
	}

	@Test
	void unenrollStudentFromCourse_whenMissing_throwsResourceNotFound() {
		when(enrollmentRepository.deleteByStudentIdAndCourseId(1L, 99L)).thenReturn(0L);

		assertThatThrownBy(() -> enrollmentService.unenrollStudentFromCourse(1L, 99L))
				.isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void unenrollStudentFromCourse_returnsWhetherCoursesRemain() {
		when(enrollmentRepository.deleteByStudentIdAndCourseId(1L, 10L)).thenReturn(1L);
		when(enrollmentRepository.countByStudentId(1L)).thenReturn(2L).thenReturn(0L);

		assertThat(enrollmentService.unenrollStudentFromCourse(1L, 10L)).isTrue();
		assertThat(enrollmentService.unenrollStudentFromCourse(1L, 10L)).isFalse();
	}

	@Test
	void findEnrolledStudentCourseDetails_calculatesTotalFee() {
		Students student = new Students();
		student.setId(1L);
		student.setFirstName("Aarav");
		student.setLastName("Sharma");
		student.setEmail("aarav@gmail.com");

		Courses c1 = new Courses();
		c1.setId(1L);
		c1.setCourseName("Java");
		c1.setFee(new BigDecimal("4999.00"));
		Courses c2 = new Courses();
		c2.setId(2L);
		c2.setCourseName("SQL");
		c2.setFee(new BigDecimal("3499.00"));

		Enrollment e1 = new Enrollment();
		e1.setStudent(student);
		e1.setCourse(c1);
		Enrollment e2 = new Enrollment();
		e2.setStudent(student);
		e2.setCourse(c2);
		student.getEnrollments().add(e1);
		student.getEnrollments().add(e2);

		when(studentRepository.findEnrolledStudentCourseDetails(1L)).thenReturn(Optional.of(student));

		EnrollmentSummaryDTO summary = enrollmentService.findEnrolledStudentCourseDetails(1L);
		assertThat(summary.getCourseCount()).isEqualTo(2);
		assertThat(summary.getTotalFee()).isEqualByComparingTo("8498.00");
		assertThat(summary.getCourseList()).hasSize(2);
	}

}
