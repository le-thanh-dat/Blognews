package com.blognews.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.blognews.model.Categories;

public class CategoriesDAO {
//GET ALL
	public List<Categories> getall() {
		String sql = "SELECT * FROM categories";
		List<Categories> list = new ArrayList<>();
		try (Connection conn = DBconnect.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				list.add(new Categories(rs.getInt("id"), rs.getString("name"), rs.getString("slug")));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return list;
	}

//POST CATEGORYS
	public boolean addcategory(String name) {
		String checkSql = "SELECT * FROM categories WHERE name = ? ";
		String sql = "INSERT INTO categories(name, slug) VALUES (?, ?)";
		try (Connection conn = DBconnect.getConnection();
				PreparedStatement ps = conn.prepareStatement(checkSql);
				PreparedStatement ps1 = conn.prepareStatement(sql)) {
			ps.setString(1, name);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				return false;
			}
			ps1.setString(1, name);
			ps1.setString(2, toSlug(name));
			ps1.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}
		return true;

	}

//DELETE CATEGORYS
	public boolean delcategory(int id) {
		String sql = "DELETE FROM categories WHERE id = ?";
		try (Connection conn = DBconnect.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, id);
			ps.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return true;
	}

//UPDATE CATEGORY
	public boolean updatecategory(String name,int id) {
		String checksql = "SELECT COUNT(*) FROM categories WHERE name = ? AND id <> ?";
		String sql = "UPDATE categories SET name = ?, slug = ? WHERE id = ?";
		try (Connection conn = DBconnect.getConnection();
				PreparedStatement pscheck = conn.prepareStatement(checksql);
				PreparedStatement ps = conn.prepareStatement(sql)) {
			pscheck.setString(1, name);
			pscheck.setInt(2, id);
			ResultSet rs = pscheck.executeQuery();
			if (rs.next() && rs.getInt(1) > 0) {
				return false; 
			}
			
			ps.setString(1, name);
			ps.setString(2, toSlug(name));
			ps.setInt(3, id);
			ps.executeUpdate();
			return true;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}
	//------TẠO SLUG------------
	    public String toSlug(String input) {
	        String s = input.toLowerCase();

	        s = s.replaceAll("[áàảãạăắằẳẵặâấầẩẫậ]", "a");
	        s = s.replaceAll("[éèẻẽẹêếềểễệ]", "e");
	        s = s.replaceAll("[íìỉĩị]", "i");
	        s = s.replaceAll("[óòỏõọôốồổỗộơớờởỡợ]", "o");
	        s = s.replaceAll("[úùủũụưứừửữự]", "u");
	        s = s.replaceAll("[ýỳỷỹỵ]", "y");
	        s = s.replaceAll("đ", "d");

	        s = s.replaceAll("[^a-z0-9]+", "-");
	        s = s.replaceAll("(^-|-$)", "");

	        return s;
	    }


}
