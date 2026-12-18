package com.serveease.model;

public class ServiceCategory {

	private int categoryId;
	private String categoryName;
	private String description;
	private boolean active;

	public ServiceCategory(int categoryId, String categoryName, String description, boolean active) {
		this.categoryId = categoryId;
		this.categoryName = categoryName;
		this.description = description;
		this.active = active;
	}

	public int getCategoryId() {
		return categoryId;
	}

	public String getCategoryName() {
		return categoryName;
	}

	public String getDescription() {
		return description;
	}

	public boolean isActive() {
		return active;
	}
}
