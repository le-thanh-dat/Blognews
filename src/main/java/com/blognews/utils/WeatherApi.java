package com.blognews.utils;

public class WeatherApi {
	private String temp;
	private String des;
	private String icon;
	public WeatherApi(String temp, String des, String icon) {
		this.temp = temp;
		this.des = des;
		this.icon = icon;
	}
	public String getTemp() {
		return temp;
	}
	public void setTemp(String temp) {
		this.temp = temp;
	}
	public String getDes() {
		return des;
	}
	public void setDes(String des) {
		this.des = des;
	}
	public String getIcon() {
		return icon;
	}
	public void setIcon(String icon) {
		this.icon = icon;
	}
	
	
}
