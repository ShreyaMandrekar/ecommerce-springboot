package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "addresses")
public class Address {

	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private int id;

	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "user_id", nullable = false)
	    private User user;

	    @Column(nullable = false)
	    private String fullName;
	    
	    @Column(nullable = false)
	    private String phone;
	    @Column(nullable = false)
	    private String addressLine1;
	    
	    private String addressLine2;
	    
	    @Column(nullable = false)
	    private String city;
	    
	    @Column(nullable = false)
	    private String state;
	    
	    @Column(nullable = false)
	    private String pincode;
	    
	    private String country = "India";

	    @Column(name = "is_default")
	    private boolean defaultAddress;

		public Address() {
			super();
			// TODO Auto-generated constructor stub
		}

		public Address(User user, String fullName, String phone, String addressLine1, String addressLine2, String city,
				String state, String pincode, String country, boolean defaultAddress) {
			super();
			this.user = user;
			this.fullName = fullName;
			this.phone = phone;
			this.addressLine1 = addressLine1;
			this.addressLine2 = addressLine2;
			this.city = city;
			this.state = state;
			this.pincode = pincode;
			this.country = country;
			this.defaultAddress = defaultAddress;
		}

		public Address(int id, User user, String fullName, String phone, String addressLine1, String addressLine2,
				String city, String state, String pincode, String country, boolean defaultAddress) {
			super();
			this.id = id;
			this.user = user;
			this.fullName = fullName;
			this.phone = phone;
			this.addressLine1 = addressLine1;
			this.addressLine2 = addressLine2;
			this.city = city;
			this.state = state;
			this.pincode = pincode;
			this.country = country;
			this.defaultAddress = defaultAddress;
		}

		public int getId() {
			return id;
		}

		public void setId(int id) {
			this.id = id;
		}

		public User getUser() {
			return user;
		}

		public void setUser(User user) {
			this.user = user;
		}

		public String getFullName() {
			return fullName;
		}

		public void setFullName(String fullName) {
			this.fullName = fullName;
		}

		public String getPhone() {
			return phone;
		}

		public void setPhone(String phone) {
			this.phone = phone;
		}

		public String getAddressLine1() {
			return addressLine1;
		}

		public void setAddressLine1(String addressLine1) {
			this.addressLine1 = addressLine1;
		}

		public String getAddressLine2() {
			return addressLine2;
		}

		public void setAddressLine2(String addressLine2) {
			this.addressLine2 = addressLine2;
		}

		public String getCity() {
			return city;
		}

		public void setCity(String city) {
			this.city = city;
		}

		public String getState() {
			return state;
		}

		public void setState(String state) {
			this.state = state;
		}

		public String getPincode() {
			return pincode;
		}

		public void setPincode(String pincode) {
			this.pincode = pincode;
		}

		public String getCountry() {
			return country;
		}

		public void setCountry(String country) {
			this.country = country;
		}

		public boolean isDefaultAddress() {
		    return defaultAddress;
		}

		public void setDefaultAddress(boolean defaultAddress) {
		    this.defaultAddress = defaultAddress;
		}


		@Override
		public String toString() {
			return "Address [id=" + id + ", fullName=" + fullName + ", phone=" + phone
					+ ", addressLine1=" + addressLine1 + ", addressLine2=" + addressLine2 + ", city=" + city
					+ ", state=" + state + ", pincode=" + pincode + ", country=" + country + ", defaultAddress=" + defaultAddress
					+ "]";
		}
	    
		@Transient
		public String getFullAddress() {

		    String address = addressLine1;

		    if (addressLine2 != null && !addressLine2.isBlank()) {
		        address += ", " + addressLine2;
		    }

		    address += ", " + city + ", " + state + " - " + pincode;

		    if (country != null && !country.isBlank()) {
		        address += ", " + country;
		    }

		    return address;
		}
}
