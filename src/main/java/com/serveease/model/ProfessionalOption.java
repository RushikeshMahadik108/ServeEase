package com.serveease.model;

public class ProfessionalOption {

	private long professionalId;
	private String fullName;
	private int experienceYears;
	private String bio;
	private String serviceCity;
	private String serviceState;
	private double averageRating;
	private int reviewCount;
	private int completedJobs;
	private boolean cityMatch;

	public ProfessionalOption(long professionalId, String fullName, int experienceYears, String bio) {
		this(professionalId, fullName, experienceYears, bio, null, null, 0.0, 0, 0, false);
	}

	public ProfessionalOption(long professionalId, String fullName, int experienceYears, String bio,
			String serviceCity, String serviceState, double averageRating, int reviewCount, int completedJobs,
			boolean cityMatch) {
		this.professionalId = professionalId;
		this.fullName = fullName;
		this.experienceYears = experienceYears;
		this.bio = bio;
		this.serviceCity = serviceCity;
		this.serviceState = serviceState;
		this.averageRating = averageRating;
		this.reviewCount = reviewCount;
		this.completedJobs = completedJobs;
		this.cityMatch = cityMatch;
	}

	public long getProfessionalId() {
		return professionalId;
	}

	public String getFullName() {
		return fullName;
	}

	public int getExperienceYears() {
		return experienceYears;
	}

	public String getBio() {
		return bio;
	}

	public String getServiceCity() {
		return serviceCity;
	}

	public String getServiceState() {
		return serviceState;
	}

	public double getAverageRating() {
		return averageRating;
	}

	public int getReviewCount() {
		return reviewCount;
	}

	public int getCompletedJobs() {
		return completedJobs;
	}

	public boolean isCityMatch() {
		return cityMatch;
	}
}
