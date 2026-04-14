package com.blognews.utils;

public class Blockadd {
	private String type;
	private String value;
	private String src;
	private String desc;
	private int sort_oder;
	// BẮT BUỘC CHO JACKSON
    public Blockadd() {
    }
	
	
	public Blockadd(String type, String value, String src, String desc, int sort_oder) {
		this.type = type;
		this.value = value;
		this.src = src;
		this.desc = desc;
		this.sort_oder = sort_oder;
	}


	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
	public String getSrc() {
		return src;
	}
	public void setSrc(String src) {
		this.src = src;
	}
	public String getDesc() {
		return desc;
	}
	public void setDesc(String desc) {
		this.desc = desc;
	}

	public int getSort_oder() {
		return sort_oder;
	}

	public void setSort_oder(int sort_oder) {
		this.sort_oder = sort_oder;
	}
	
	
	
	
	
}
