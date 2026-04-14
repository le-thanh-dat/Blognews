package com.blognews.model;

import java.sql.Timestamp;
import java.util.List;

import com.blognews.utils.Blockadd;


public class Article {
	private int id;
	private String title;
	private String slug;
	private String thumbnail;
	private String content;
	private int author_id;
	private String authorName;
	private int views;
	
	private Timestamp created_at;
	private Timestamp updated_at;
	
	private List<String> categories;
    private String block;
	
	public Article(int id, String title, String slug, String thumbnail, String content, int author_id,
			String authorName, Timestamp created_at, Timestamp updated_at, List<String> categories, String block,int view) {
		super();
		this.views = view;
		this.id = id;
		this.title = title;
		this.slug = slug;
		this.thumbnail = thumbnail;
		this.content = content;
		this.author_id = author_id;
		this.authorName = authorName;
		this.created_at = created_at;
		this.updated_at = updated_at;
		this.categories = categories;
		this.block = block;
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getSlug() {
		return slug;
	}
	public void setSlug(String slug) {
		this.slug = slug;
	}
	public String getThumbnail() {
		return thumbnail;
	}
	public void setThumbnail(String thumbnail) {
		this.thumbnail = thumbnail;
	}
	public String getContent() {
		return content;
	}
	public void setContent(String content) {
		this.content = content;
	}
	public int getAuthor_id() {
		return author_id;
	}
	public void setAuthor_id(int author_id) {
		this.author_id = author_id;
	}
	public Timestamp getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Timestamp created_at) {
		this.created_at = created_at;
	}
	public Timestamp getUpdated_at() {
		return updated_at;
	}
	public void setUpdated_at(Timestamp updated_at) {
		this.updated_at = updated_at;
	}
	public String getAuthorName() {
		return authorName;
	}
	public void setAuthorName(String authorName) {
		this.authorName = authorName;
	}
	public List<String> getCategories() {
		return categories;
	}
	public void setCategories(List<String> categories) {
		this.categories = categories;
	}
	public String getBlock() {
		return block;
	}
	public void setBlock(String block) {
		this.block = block;
	}
	public int getViews() {
		return views;
	}
	public void setViews(int views) {
		this.views = views;
	}
	
	
	
	
	
	
}
