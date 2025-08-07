package com.retro.backend.payload.response;

import lombok.Data;

import java.util.List;

@Data
public class UserInfoResponse {
	private Long id;
	private String username;
	private String email;
	private List<String> roles;
	private String token; // JWT token
	// Location information
	private String country;
	private String city;
	private String region;
	private String timezone;
	private Double latitude;
	private Double longitude;

	public UserInfoResponse(Long id, String username, String email, List<String> roles) {
		this.id = id;
		this.username = username;
		this.email = email;
		this.roles = roles;
	}

	public UserInfoResponse(Long id, String username, String email, List<String> roles, 
						   String country, String city, String region, String timezone,
						   Double latitude, Double longitude) {
		this.id = id;
		this.username = username;
		this.email = email;
		this.roles = roles;
		this.country = country;
		this.city = city;
		this.region = region;
		this.timezone = timezone;
		this.latitude = latitude;
		this.longitude = longitude;
	}
}
