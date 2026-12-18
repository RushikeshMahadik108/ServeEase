package com.serveease.model;

import java.math.BigDecimal;

public class Service {

	private int serviceId;
	private int categoryId;
	private String categoryName;
	private String serviceName;
	private String description;
	private BigDecimal basePrice;
	private int durationMinutes;
	private boolean active;
	private double averageRating;
	private int reviewCount;

	public Service(int serviceId, int categoryId, String categoryName, String serviceName, String description,
			BigDecimal basePrice, int durationMinutes) {
		this(serviceId, categoryId, categoryName, serviceName, description, basePrice, durationMinutes, true, 0.0, 0);
	}

	public Service(int serviceId, int categoryId, String categoryName, String serviceName, String description,
			BigDecimal basePrice, int durationMinutes, boolean active, double averageRating, int reviewCount) {
		this.serviceId = serviceId;
		this.categoryId = categoryId;
		this.categoryName = categoryName;
		this.serviceName = serviceName;
		this.description = description;
		this.basePrice = basePrice;
		this.durationMinutes = durationMinutes;
		this.active = active;
		this.averageRating = averageRating;
		this.reviewCount = reviewCount;
	}

	public int getServiceId() {
		return serviceId;
	}

	public int getCategoryId() {
		return categoryId;
	}

	public String getCategoryName() {
		return categoryName;
	}

	public String getServiceName() {
		return serviceName;
	}

	public String getDescription() {
		return description;
	}

	public BigDecimal getBasePrice() {
		return basePrice;
	}

	public int getDurationMinutes() {
		return durationMinutes;
	}

	public boolean isActive() {
		return active;
	}

	public double getAverageRating() {
		return averageRating;
	}

	public int getReviewCount() {
		return reviewCount;
	}
}
