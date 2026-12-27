package com.cwm.studentmanagement;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityAndControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void root_unauthenticated_redirectsToLogin() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login"));
	}

	@Test
	void adminLogin_redirectsToDashboard() throws Exception {
		mockMvc.perform(formLogin("/login").user("Admin").password("admin@123"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/dashboard"));
	}

	@Test
	void studentLogin_redirectsToStudentDashboard() throws Exception {
		mockMvc.perform(formLogin("/login").user("student").password("student@123"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/student/dashboard"));
	}

	@Test
	void adminCanAccessAdminPages_andGets404OnMissingStudent() throws Exception {
		mockMvc.perform(get("/dashboard").with(user("Admin").roles("ADMIN")))
				.andExpect(status().isOk())
				.andExpect(view().name("dashboard"));

		mockMvc.perform(get("/students/list").param("keyword", "Aarav").with(user("Admin").roles("ADMIN")))
				.andExpect(status().isOk())
				.andExpect(view().name("students"));

		mockMvc.perform(get("/students/99999").with(user("Admin").roles("ADMIN")))
				.andExpect(status().isNotFound())
				.andExpect(view().name("404"));
	}

	@Test
	void studentCanAccessStudentPortal_andIsDeniedAdminPages() throws Exception {
		mockMvc.perform(get("/student/dashboard").with(user("student").roles("STUDENT")))
				.andExpect(status().isOk())
				.andExpect(view().name("student/dashboard"));

		mockMvc.perform(get("/student/courses").with(user("student").roles("STUDENT")))
				.andExpect(status().isOk())
				.andExpect(view().name("student/courses"));

		mockMvc.perform(get("/student/profile").with(user("student").roles("STUDENT")))
				.andExpect(status().isOk())
				.andExpect(view().name("student/profile"));

		mockMvc.perform(get("/dashboard").with(user("student").roles("STUDENT")))
				.andExpect(status().isForbidden())
				.andExpect(forwardedUrl("/403"));

		mockMvc.perform(get("/students/list").with(user("student").roles("STUDENT")))
				.andExpect(status().isForbidden())
				.andExpect(forwardedUrl("/403"));
	}

	@Test
	void adminIsDeniedStudentPortal() throws Exception {
		mockMvc.perform(get("/student/dashboard").with(user("Admin").roles("ADMIN")))
				.andExpect(status().isForbidden())
				.andExpect(forwardedUrl("/403"));
	}

	@Test
	void createStudent_rejectsInvalidEmailAndPhone() throws Exception {
		mockMvc.perform(post("/students/save")
						.with(user("Admin").roles("ADMIN"))
						.with(csrf())
						.param("firstName", "Test")
						.param("lastName", "User")
						.param("email", "not-an-email")
						.param("phoneNumber", "abc"))
				.andExpect(status().isOk())
				.andExpect(view().name("add-student"))
				.andExpect(model().attributeHasFieldErrors("studentDto", "email", "phoneNumber"));
	}

	@Test
	void createCourse_rejectsNegativeFee() throws Exception {
		mockMvc.perform(post("/course")
						.with(user("Admin").roles("ADMIN"))
						.with(csrf())
						.param("courseName", "Bad Course")
						.param("courseCode", "BAD01")
						.param("duration", "1 Month")
						.param("fee", "-100"))
				.andExpect(status().isOk())
				.andExpect(view().name("add-course"))
				.andExpect(model().attributeHasFieldErrors("courseDto", "fee"));
	}

	@Test
	void studentProfile_updatesContactDetails_andValidatesPhone() throws Exception {
		mockMvc.perform(post("/student/profile")
						.with(user("student").roles("STUDENT"))
						.with(csrf())
						.param("phoneNumber", "invalid-phone")
						.param("address", "123 New Lane"))
				.andExpect(status().isOk())
				.andExpect(view().name("student/profile"))
				.andExpect(model().attributeHasFieldErrors("profileDto", "phoneNumber"));

		mockMvc.perform(post("/student/profile")
						.with(user("student").roles("STUDENT"))
						.with(csrf())
						.param("phoneNumber", "9988776655")
						.param("address", "42 Aurora Avenue, Bangalore"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/student/profile"));
	}

}
