package com.serveease.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Review {

	private long reviewId;
	private long bookingId;
	private long customerId;
	private String customerName;
	private long professionalId;
	private int serviceId;
	private int rating;
	private String comment;
	private LocalDateTime createdAt;

	public Review(long reviewId, long bookingId, long customerId, String customerName, long professionalId,
			int serviceId, int rating, String comment, LocalDateTime createdAt) {
		this.reviewId = reviewId;
		this.bookingId = bookingId;
		this.customerId = customerId;
		this.customerName = customerName;
		this.professionalId = professionalId;
		this.serviceId = serviceId;
		this.rating = rating;
		this.comment = comment;
		this.createdAt = createdAt;
	}

	public long getReviewId() {
		return reviewId;
	}

	public long getBookingId() {
		return bookingId;
	}

	public long getCustomerId() {
		return customerId;
	}

	public String getCustomerName() {
		return customerName;
	}

	public long getProfessionalId() {
		return professionalId;
	}

	public int getServiceId() {
		return serviceId;
	}

	public int getRating() {
		return rating;
	}

	public String getComment() {
		return comment;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public String getFormattedCreatedAt() {
		return createdAt == null ? "" : createdAt.format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
	}
}
