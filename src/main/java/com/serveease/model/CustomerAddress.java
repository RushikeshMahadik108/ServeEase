
package com.serveease.model;

public class CustomerAddress {

	private long addressId;
	private long customerId;
	private String addressLabel;
	private String addressLine;
	private String landmark;
	private String city;
	private String state;
	private String postalCode;
	private boolean defaultAddress;

	public CustomerAddress(long addressId, long customerId, String addressLabel, String addressLine, String landmark,
			String city, String state, String postalCode, boolean defaultAddress) {

		this.addressId = addressId;
		this.customerId = customerId;
		this.addressLabel = addressLabel;
		this.addressLine = addressLine;
		this.landmark = landmark;
		this.city = city;
		this.state = state;
		this.postalCode = postalCode;
		this.defaultAddress = defaultAddress;
	}

	public CustomerAddress(long customerId, String addressLabel, String addressLine, String landmark, String city,
			String state, String postalCode) {

		this(0, customerId, addressLabel, addressLine, landmark, city, state, postalCode, false);
	}

	public long getAddressId() {
		return addressId;
	}

	public long getCustomerId() {
		return customerId;
	}

	public String getAddressLabel() {
		return addressLabel;
	}

	public String getAddressLine() {
		return addressLine;
	}

	public String getLandmark() {
		return landmark;
	}

	public String getCity() {
		return city;
	}

	public String getState() {
		return state;
	}

	public String getPostalCode() {
		return postalCode;
	}

	public boolean isDefaultAddress() {
		return defaultAddress;
	}
}