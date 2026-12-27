package com.cwm.studentmanagement.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/*
 * Copyright (c) 2026 Anushka Singh
 * Licensed under the MIT License.
 */

public class StudentProfileUpdateDTO {

	@Pattern(regexp = "^$|^[0-9+\\-()\\s]{7,20}$", message = "Please enter a valid phone number")
	private String phoneNumber;

	@Size(max = 500, message = "Address must be within 500 characters")
	private String address;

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

}
