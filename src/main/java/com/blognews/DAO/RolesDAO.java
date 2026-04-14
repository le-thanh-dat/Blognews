package com.blognews.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.blognews.model.Roles;

public class RolesDAO {
	// -------get all
	public List<Roles> getall() {
		List<Roles> list = new ArrayList<>();
		String sql = "SELECT * FROM roles";
		try (Connection conn = DBconnect.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				list.add(new Roles(rs.getInt("id"), rs.getString("name")));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return list;
	}

	// ------------find id--
	public String find(int id) {
		String sql = "SELECT * FROM roles WHERE id = ?";
		try (Connection conn = DBconnect.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				) {
				ps.setInt(1, id);
				ResultSet rs = ps.executeQuery();
			while(rs.next()) {
				return rs.getString("name");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "null";
	}

	// ------tao quyen admin voi user
	public void createroles() {
		if (getall().size() > 0) {
			return;
		} else {
			String sql = "INSERT INTO roles(name) VALUES ('admin')";
			String sql1 = "INSERT INTO roles(name) VALUES ('user')";
			try (Connection conn = DBconnect.getConnection();
					PreparedStatement ps = conn.prepareStatement(sql);
					PreparedStatement ps1 = conn.prepareStatement(sql1)) {
				ps.executeUpdate();
				ps1.executeUpdate();
			} catch (Exception e) {
				e.printStackTrace();
			}

		}
	}
}
