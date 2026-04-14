package com.blognews.model;

import java.sql.Timestamp;

public class Users {
	private int id;
	private String username;
	private String password;
	private String email;
	private String avatar;
	private int role_id;
	private Timestamp created_at;
	private String getrole_id;
	private String token;
	public Users(int id, String username, String password, String email, String avatar, int role_id,
			Timestamp created_at, String getrole_id) {
		this.id = id;
		this.username = username;
		this.password = password;
		this.email = email;
		this.avatar = avatar;
		this.role_id = role_id;
		this.created_at = created_at;
		this.getrole_id = getrole_id;
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getAvatar() {
		return avatar;
	}
	public void setAvatar(String avatar) {
		this.avatar = avatar;
	}
	public int getRole_id() {
		return role_id;
	}
	public void setRole_id(int role_id) {
		this.role_id = role_id;
	}
	public Timestamp getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Timestamp created_at) {
		this.created_at = created_at;
	}

	public String getGetrole_id() {
		return getrole_id;
	}

	public void setGetrole_id(String getrole_id) {
		this.getrole_id = getrole_id;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	
	
	
	
	
	
	
}
