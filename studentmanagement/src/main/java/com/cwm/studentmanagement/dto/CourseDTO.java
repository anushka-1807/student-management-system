package com.cwm.studentmanagement.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

public class CourseDTO {
	
	private Long id;
	
	@NotBlank(message = "Course name is required.")
	@Size(max = 150, message = "Max of 150 characters allowed")
	private String courseName;
	
	@NotBlank(message = "Course code is required.")
	@Size(max = 50, message = "Max of 50 characters allowed")
	private String courseCode;
	
	@NotBlank(message = "Course duration is required.")
	@Size(max = 50, message = "Max of 50 characters allowed")
	private String duration;

	@NotNull(message = "Course fee is required.")
	@DecimalMin(value = "0.00", message = "Course fee cannot be negative.")
	@Digits(integer = 10, fraction = 2, message = "Course fee must be a valid amount with up to 2 decimals.")
	private BigDecimal fee;

	@Size(max = 500, message = "Max of 500 characters allowed")
	private String description;
    
	private boolean active;

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getCourseName() {
		return courseName;
	}

	public void setCourseName(String courseName) {
		this.courseName = courseName;
	}

	public String getCourseCode() {
		return courseCode;
	}

	public void setCourseCode(String courseCode) {
		this.courseCode = courseCode;
	}

	public String getDuration() {
		return duration;
	}

	public void setDuration(String duration) {
		this.duration = duration;
	}

	public BigDecimal getFee() {
		return fee;
	}

	public void setFee(BigDecimal fee) {
		this.fee = fee;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
    
    

}
