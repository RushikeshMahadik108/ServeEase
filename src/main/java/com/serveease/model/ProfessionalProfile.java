package com.serveease.model;

public class ProfessionalProfile {

	private long userId;
	private String fullName;
	private String email;
	private String phone;
	private String accountStatus;
	private int experienceYears;
	private String bio;
	private String verificationStatus;
	private String serviceCity;
	private String serviceState;
	private boolean available;
	private String serviceNames;
	private double averageRating;
	private int reviewCount;
	private int completedJobs;

	public ProfessionalProfile() {
	}

	public ProfessionalProfile(long userId, String fullName, String email, String phone, String accountStatus,
			int experienceYears, String bio, String verificationStatus, String serviceCity, String serviceState,
			boolean available, String serviceNames, double averageRating, int reviewCount, int completedJobs) {
		this.userId = userId;
		this.fullName = fullName;
		this.email = email;
		this.phone = phone;
		this.accountStatus = accountStatus;
		this.experienceYears = experienceYears;
		this.bio = bio;
		this.verificationStatus = verificationStatus;
		this.serviceCity = serviceCity;
		this.serviceState = serviceState;
		this.available = available;
		this.serviceNames = serviceNames;
		this.averageRating = averageRating;
		this.reviewCount = reviewCount;
		this.completedJobs = completedJobs;
	}

	public long getUserId() {
		return userId;
	}

	public void setUserId(long userId) {
		this.userId = userId;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getAccountStatus() {
		return accountStatus;
	}

	public void setAccountStatus(String accountStatus) {
		this.accountStatus = accountStatus;
	}

	public int getExperienceYears() {
		return experienceYears;
	}

	public void setExperienceYears(int experienceYears) {
		this.experienceYears = experienceYears;
	}

	public String getBio() {
		return bio;
	}

	public void setBio(String bio) {
		this.bio = bio;
	}

	public String getVerificationStatus() {
		return verificationStatus;
	}

	public void setVerificationStatus(String verificationStatus) {
		this.verificationStatus = verificationStatus;
	}

	public String getServiceCity() {
		return serviceCity;
	}

	public void setServiceCity(String serviceCity) {
		this.serviceCity = serviceCity;
	}

	public String getServiceState() {
		return serviceState;
	}

	public void setServiceState(String serviceState) {
		this.serviceState = serviceState;
	}

	public boolean isAvailable() {
		return available;
	}

	public void setAvailable(boolean available) {
		this.available = available;
	}

	public String getServiceNames() {
		return serviceNames;
	}

	public void setServiceNames(String serviceNames) {
		this.serviceNames = serviceNames;
	}

	public double getAverageRating() {
		return averageRating;
	}

	public void setAverageRating(double averageRating) {
		this.averageRating = averageRating;
	}

	public int getReviewCount() {
		return reviewCount;
	}

	public void setReviewCount(int reviewCount) {
		this.reviewCount = reviewCount;
	}

	public int getCompletedJobs() {
		return completedJobs;
	}

	public void setCompletedJobs(int completedJobs) {
		this.completedJobs = completedJobs;
	}
}
