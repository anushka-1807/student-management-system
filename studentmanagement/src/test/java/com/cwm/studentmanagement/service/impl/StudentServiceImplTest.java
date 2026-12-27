package com.cwm.studentmanagement.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.cwm.studentmanagement.dto.StudentDTO;
import com.cwm.studentmanagement.exception.ResourceNotFoundException;
import com.cwm.studentmanagement.model.Students;
import com.cwm.studentmanagement.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

	@Mock
	private StudentRepository studentRepository;

	private StudentServiceImpl studentService;

	@BeforeEach
	void setUp() {
		studentService = new StudentServiceImpl(studentRepository, new ModelMapper());
	}

	@Test
	void getStudentById_whenMissing_throwsResourceNotFound() {
		when(studentRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> studentService.getStudentById(99L))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessageContaining("99");
	}

	@Test
	void toggleStudentStatus_flipsActiveFlag() {
		Students student = new Students();
		student.setId(1L);
		student.setFirstName("Aarav");
		student.setLastName("Sharma");
		student.setEmail("aarav@example.com");
		student.setActive(true);

		when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
		when(studentRepository.save(any(Students.class))).thenAnswer(inv -> inv.getArgument(0));

		StudentDTO deactivated = studentService.toggleStudentStatus(1L);
		assertThat(deactivated.isActive()).isFalse();

		StudentDTO reactivated = studentService.toggleStudentStatus(1L);
		assertThat(reactivated.isActive()).isTrue();
	}

	@Test
	void getStudents_normalizesKeywordAndStatusFilters() {
		Page<Students> emptyPage = new PageImpl<>(List.of());
		when(studentRepository.searchStudents(isNull(), eq(Boolean.TRUE), any(Pageable.class))).thenReturn(emptyPage);
		when(studentRepository.searchStudents(eq("aarav"), eq(Boolean.FALSE), any(Pageable.class))).thenReturn(emptyPage);
		when(studentRepository.searchStudents(eq("priya"), isNull(), any(Pageable.class))).thenReturn(emptyPage);

		studentService.getStudents(0, 10, "   ", "active");
		verify(studentRepository).searchStudents(isNull(), eq(Boolean.TRUE), any(Pageable.class));

		studentService.getStudents(0, 10, " aarav ", "inactive");
		verify(studentRepository).searchStudents(eq("aarav"), eq(Boolean.FALSE), any(Pageable.class));

		studentService.getStudents(0, 10, "priya", "all");
		verify(studentRepository).searchStudents(eq("priya"), isNull(), any(Pageable.class));
	}

}
