package com.cwm.studentmanagement;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class RestApiAndSwaggerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void openApiDocsAndSwaggerUi_areAccessible() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("/api/v1/students")))
				.andExpect(content().string(containsString("/api/v1/courses")))
				.andExpect(content().string(containsString("/api/v1/enrollments")))
				.andExpect(content().string(containsString("/api/v1/dashboard/stats")));

		mockMvc.perform(get("/swagger-ui.html"))
				.andExpect(status().is3xxRedirection());
	}

	@Test
	void api_unauthenticated_returns401Json() throws Exception {
		mockMvc.perform(get("/api/v1/students"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.status").value(401));
	}

	@Test
	void studentRole_canReadCourses_butIsDeniedAdminEndpoints() throws Exception {
		mockMvc.perform(get("/api/v1/courses").with(httpBasic("student", "student@123")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray());

		mockMvc.perform(get("/api/v1/students").with(httpBasic("student", "student@123")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.status").value(403));

		mockMvc.perform(post("/api/v1/courses")
						.with(httpBasic("student", "student@123"))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"courseName\":\"Test\",\"courseCode\":\"TST1\",\"duration\":\"1 Month\",\"fee\":100}"))
				.andExpect(status().isForbidden());
	}

	@Test
	void admin_dashboardAndValidationAndNotFoundWork() throws Exception {
		mockMvc.perform(get("/api/v1/dashboard/stats").with(httpBasic("Admin", "admin@123")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalStudents").isNumber())
				.andExpect(jsonPath("$.totalCourses").isNumber());

		mockMvc.perform(get("/api/v1/students/99999").with(httpBasic("Admin", "admin@123")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));

		mockMvc.perform(post("/api/v1/students")
						.with(httpBasic("Admin", "admin@123"))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"firstName\":\"\",\"lastName\":\"X\",\"email\":\"bad\",\"phoneNumber\":\"abc\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fieldErrors.firstName").exists())
				.andExpect(jsonPath("$.fieldErrors.email").exists())
				.andExpect(jsonPath("$.fieldErrors.phoneNumber").exists());
	}

	@Test
	void admin_studentLifecycleAndEnrollmentApiFlow() throws Exception {
		String createBody = """
				{
				  "firstName": "API",
				  "lastName": "Tester",
				  "email": "api.tester@example.com",
				  "phoneNumber": "9876501234",
				  "address": "Test Street"
				}
				""";

		MvcResult created = mockMvc.perform(post("/api/v1/students")
						.with(httpBasic("Admin", "admin@123"))
						.contentType(MediaType.APPLICATION_JSON)
						.content(createBody))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value("api.tester@example.com"))
				.andReturn();

		JsonNode studentJson = objectMapper.readTree(created.getResponse().getContentAsString());
		long studentId = studentJson.get("id").asLong();

		// Duplicate email returns 409 Conflict
		mockMvc.perform(post("/api/v1/students")
						.with(httpBasic("Admin", "admin@123"))
						.contentType(MediaType.APPLICATION_JSON)
						.content(createBody))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409));

		// Toggle status flips active flag
		mockMvc.perform(patch("/api/v1/students/" + studentId + "/toggle-status")
						.with(httpBasic("Admin", "admin@123")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.active").value(false));

		// Enroll and unenroll via REST API
		mockMvc.perform(post("/api/v1/enrollments")
						.with(httpBasic("Admin", "admin@123"))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"studentId\":" + studentId + ",\"courseIds\":[1]}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.courseCount").value(1));

		mockMvc.perform(delete("/api/v1/enrollments/students/" + studentId + "/courses/1")
						.with(httpBasic("Admin", "admin@123")))
				.andExpect(status().isNoContent());
	}

}
