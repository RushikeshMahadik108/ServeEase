package com.serveease.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Booking {

	private long bookingId;
	private int serviceId;
	private String serviceName;
	private String serviceAddressSnapshot;
	private LocalDateTime scheduledAt;
	private BigDecimal priceAtBooking;
	private String status;
	private String customerNotes;
	private String professionalName;
	private String paymentStatus;
	private Integer reviewRating;
	private String reviewComment;

	public Booking(long bookingId, String serviceName, String serviceAddressSnapshot, LocalDateTime scheduledAt,
			BigDecimal priceAtBooking, String status, String customerNotes, String professionalName) {
		this(bookingId, 0, serviceName, serviceAddressSnapshot, scheduledAt, priceAtBooking, status, customerNotes,
				professionalName, "PENDING", null, null);
	}

	public Booking(long bookingId, int serviceId, String serviceName, String serviceAddressSnapshot,
			LocalDateTime scheduledAt, BigDecimal priceAtBooking, String status, String customerNotes,
			String professionalName, String paymentStatus, Integer reviewRating, String reviewComment) {
		this.bookingId = bookingId;
		this.serviceId = serviceId;
		this.serviceName = serviceName;
		this.serviceAddressSnapshot = serviceAddressSnapshot;
		this.scheduledAt = scheduledAt;
		this.priceAtBooking = priceAtBooking;
		this.status = status;
		this.customerNotes = customerNotes;
		this.professionalName = professionalName;
		this.paymentStatus = paymentStatus;
		this.reviewRating = reviewRating;
		this.reviewComment = reviewComment;
	}

	public long getBookingId() {
		return bookingId;
	}

	public int getServiceId() {
		return serviceId;
	}

	public String getServiceName() {
		return serviceName;
	}

	public String getServiceAddressSnapshot() {
		return serviceAddressSnapshot;
	}

	public LocalDateTime getScheduledAt() {
		return scheduledAt;
	}

	public String getFormattedScheduledAt() {
		return scheduledAt.format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
	}

	public String getIsoScheduledAt() {
		return scheduledAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
	}

	public BigDecimal getPriceAtBooking() {
		return priceAtBooking;
	}

	public String getStatus() {
		return status;
	}

	public String getCustomerNotes() {
		return customerNotes;
	}

	public String getProfessionalName() {
		return professionalName;
	}

	public String getPaymentStatus() {
		return paymentStatus;
	}

	public Integer getReviewRating() {
		return reviewRating;
	}

	public String getReviewComment() {
		return reviewComment;
	}
}
