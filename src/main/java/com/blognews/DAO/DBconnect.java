package com.blognews.DAO;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBconnect {
	public static String url = "jdbc:mysql://localhost:3306/blognews";
	public static String user = "root";
	public static String pass = "abc@123";

	public static Connection getConnection() {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			return DriverManager.getConnection(url, user, pass);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}

	}
}
