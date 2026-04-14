package com.blognews.model;

import java.sql.Timestamp;


public class Likes {
	private int id;
	private int article_id;
	private int user_id;
	private Timestamp created_at;
	public Likes(int id, int article_id, int user_id, Timestamp created_at) {
		super();
		this.id = id;
		this.article_id = article_id;
		this.user_id = user_id;
		this.created_at = created_at;
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public int getArticle_id() {
		return article_id;
	}
	public void setArticle_id(int article_id) {
		this.article_id = article_id;
	}
	public int getUser_id() {
		return user_id;
	}
	public void setUser_id(int user_id) {
		this.user_id = user_id;
	}
	public Timestamp getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Timestamp created_at) {
		this.created_at = created_at;
	}
	
	
	
	
}
