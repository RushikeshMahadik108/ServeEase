package com.serveease.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ProfessionalBooking {

	private long bookingId;
	private String customerName;
	private String customerPhone;
	private String serviceName;
	private String serviceAddress;
	private LocalDateTime scheduledAt;
	private BigDecimal price;
	private String customerNotes;
	private String status;

	public ProfessionalBooking(long bookingId, String customerName, String serviceName, String serviceAddress,
			LocalDateTime scheduledAt, BigDecimal price, String customerNotes, String status) {
		this(bookingId, customerName, null, serviceName, serviceAddress, scheduledAt, price, customerNotes, status);
	}

	public ProfessionalBooking(long bookingId, String customerName, String customerPhone, String serviceName,
			String serviceAddress, LocalDateTime scheduledAt, BigDecimal price, String customerNotes, String status) {
		this.bookingId = bookingId;
		this.customerName = customerName;
		this.customerPhone = customerPhone;
		this.serviceName = serviceName;
		this.serviceAddress = serviceAddress;
		this.scheduledAt = scheduledAt;
		this.price = price;
		this.customerNotes = customerNotes;
		this.status = status;
	}

	public long getBookingId() {
		return bookingId;
	}

	public String getCustomerName() {
		return customerName;
	}

	public String getCustomerPhone() {
		return customerPhone;
	}

	public String getServiceName() {
		return serviceName;
	}

	public String getServiceAddress() {
		return serviceAddress;
	}

	public LocalDateTime getScheduledAt() {
		return scheduledAt;
	}

	public String getFormattedScheduledAt() {
		return scheduledAt.format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
	}

	public BigDecimal getPrice() {
		return price;
	}

	public String getCustomerNotes() {
		return customerNotes;
	}

	public String getStatus() {
		return status;
	}
}
