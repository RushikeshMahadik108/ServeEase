package com.serveease.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ProfessionalEnquiry {

	private long enquiryId;
	private String fullName;
	private String email;
	private String phone;
	private String city;
	private String status;
	private LocalDateTime createdAt;

	public ProfessionalEnquiry(long enquiryId, String fullName, String email, String phone, String city, String status,
			LocalDateTime createdAt) {
		this.enquiryId = enquiryId;
		this.fullName = fullName;
		this.email = email;
		this.phone = phone;
		this.city = city;
		this.status = status;
		this.createdAt = createdAt;
	}

	public long getEnquiryId() {
		return enquiryId;
	}

	public String getFullName() {
		return fullName;
	}

	public String getEmail() {
		return email;
	}

	public String getPhone() {
		return phone;
	}

	public String getCity() {
		return city;
	}

	public String getStatus() {
		return status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public String getFormattedCreatedAt() {
		return createdAt == null ? "" : createdAt.format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
	}
}
