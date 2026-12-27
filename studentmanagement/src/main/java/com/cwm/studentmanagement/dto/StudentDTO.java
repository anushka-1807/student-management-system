package com.cwm.studentmanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

public class StudentDTO {
	
	private Long id;
	
	@NotBlank(message = "First name is required")
	@Size(max = 100, message = "First name must be within 100 characters")
	private String firstName;
	
	@NotBlank(message = "Last name is required")
	@Size(max = 100, message = "Last name must be within 100 characters")
	private String lastName;
	
	@NotBlank(message = "Email is required")
	@Email(message = "Please enter a valid email address")
	@Size(max = 150, message = "Email must be within 150 characters")
	private String email;
	
	@Pattern(regexp = "^$|^[0-9+\\-()\\s]{7,20}$", message = "Please enter a valid phone number")
	private String phoneNumber;
	
	@Size(max = 500, message = "Address must be within 500 characters")
	private String address;
	
	private boolean active;
	

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

}
