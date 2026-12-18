package com.serveease.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AdminBookingSummary {

	private long bookingId;
	private String customerName;
	private String professionalName;
	private String serviceName;
	private LocalDateTime scheduledAt;
	private BigDecimal priceAtBooking;
	private String status;
	private String paymentStatus;

	public AdminBookingSummary(long bookingId, String customerName, String professionalName, String serviceName,
			LocalDateTime scheduledAt, BigDecimal priceAtBooking, String status, String paymentStatus) {
		this.bookingId = bookingId;
		this.customerName = customerName;
		this.professionalName = professionalName;
		this.serviceName = serviceName;
		this.scheduledAt = scheduledAt;
		this.priceAtBooking = priceAtBooking;
		this.status = status;
		this.paymentStatus = paymentStatus;
	}

	public long getBookingId() {
		return bookingId;
	}

	public String getCustomerName() {
		return customerName;
	}

	public String getProfessionalName() {
		return professionalName;
	}

	public String getServiceName() {
		return serviceName;
	}

	public LocalDateTime getScheduledAt() {
		return scheduledAt;
	}

	public String getFormattedScheduledAt() {
		return scheduledAt.format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
	}

	public BigDecimal getPriceAtBooking() {
		return priceAtBooking;
	}

	public String getStatus() {
		return status;
	}

	public String getPaymentStatus() {
		return paymentStatus;
	}
}
