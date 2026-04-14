package com.blognews.DAO;

import java.security.PublicKey;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.mindrot.jbcrypt.BCrypt;

import com.blognews.model.Users;


public class UsersDAO {
	//-----------------------------get all---------------------
	public List<Users> getall() {
		List<Users> list = new ArrayList<>();
		RolesDAO dao = new RolesDAO();
		String sql = "SELECT * FROM users";
		try (Connection conn = DBconnect.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				String role = dao.find(rs.getInt("role_id"));
				list.add(new Users(rs.getInt("id"), rs.getString("username"), rs.getString("password"),
						rs.getString("email"), rs.getString("avatar"), rs.getInt("role_id"),
						rs.getTimestamp("created_at"), role));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return list;
	}

	//---------------------------------get one----------------------\
	public int get1(int id) {
		List<Users> ds = getall();
		for (int i = 0; i < ds.size(); i++) {
			if (ds.get(i).getId() == id) {
				return id;
			}
		}
		return -1;
	}

	//------------------imspect admin-------------
	public boolean inspectadmin(int id) {
		List<Users> ds = getall();
		for (int i = 0; i < ds.size(); i++) {
			if (ds.get(i).getId() == id && ds.get(i).getRole_id() == 1) {
				return true;
			}
		}
		return false;
	}

	//---------------------------------REGISTER------------------------------------------------
	public int register(String username, String password, String email, String avatar) {
		String checkSql = "SELECT * FROM users WHERE username = ? OR email = ?";
		String sql = "INSERT INTO users(username, password, email, avatar,role_id) VALUES (?, ?, ?, ?, ?)";

		try (Connection conn = DBconnect.getConnection();
				PreparedStatement ps = conn.prepareStatement(checkSql);
				PreparedStatement ps1 = conn.prepareStatement(sql)) {
			ps.setString(1, username);
			ps.setString(2, email);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return -1;
			}
			String hash = BCrypt.hashpw(password, BCrypt.gensalt());// mã hóa password
			ps1.setString(1, username);
			ps1.setString(2, hash);
			ps1.setString(3, email);
			ps1.setString(4, avatar);
			ps1.setInt(5, 2);
			ps1.executeUpdate();
			return 1;

		} catch (Exception e) {
			e.printStackTrace();
		}
		return -2;
	}
	//----------------------------------CREATE ADMIN DEFAULT ----------------------------------

	public void createadmin() {
		String checkSql = "SELECT * FROM users WHERE username = ? OR email = ?";
		String sql = "INSERT INTO users(username, password, email,role_id,avatar) VALUES (?, ?, ?, ?, ?)";
		String admin = "administrator";
		String email = "adminblog@gmail.com";
		String password = "abc@123"; 
		String avatar = "user.png";
		int role = 1;// quyen admin
		try (Connection conn = DBconnect.getConnection();
				PreparedStatement ps = conn.prepareStatement(checkSql);
				PreparedStatement ps1 = conn.prepareStatement(sql)) {
			ps.setString(1, admin);
			ps.setString(2, email);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				return;
			}
			String hash = BCrypt.hashpw(password, BCrypt.gensalt());// mã hóa
			ps1.setString(1, admin);
			ps1.setString(2, hash);
			ps1.setString(3, email);
			ps1.setInt(4, role);
			ps1.setString(5, avatar);
			ps1.executeUpdate();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	//------------------------------------LOGIN--------------------------------------------------

	public Users login(String email, String password) {
		Users us = null;
		String sql = "SELECT * FROM users WHERE email = ?";
		try (Connection conn = DBconnect.getConnection(); PreparedStatement ps = conn.prepareStatement(sql);) {
			ps.setString(1, email);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				String hashpass = rs.getString("password");
				if (BCrypt.checkpw(password, hashpass)) {
					String username = rs.getString("username");
					String avatar = rs.getString("avatar");
					int a = rs.getInt("id");
					int role = rs.getInt("role_id");
					Timestamp ts = rs.getTimestamp("created_at");
					us = new Users(a, username, password, email, avatar, role, ts, null);
					return us;
				}

			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return us;
	}
	//-----------------------------------DELETE USERS-------------------------------------------------

	public boolean deleteuser(int id) {
		String sql = "DELETE FROM users WHERE id = ?";
		try (Connection conn = DBconnect.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			if (get1(id) != -1) {
				ps.setInt(1, id);
				ps.executeUpdate();
				return true;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	//--------------------------UPDATE USER-------------
	public boolean updateuser(int id, String username, String email, String avatar, int role) {
		String checksql = "SELECT COUNT(*) FROM users WHERE (username = ? OR email = ?) AND id <> ?";
		String sql = "UPDATE users SET username = ?, email = ?, avatar = ?, role_id = ? WHERE id = ?";
		try (Connection conn = DBconnect.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				PreparedStatement ps1 = conn.prepareStatement(checksql)) {
			ps1.setString(1, username);
			ps1.setString(2, email);
			ps1.setInt(3, id);
			ResultSet rs = ps1.executeQuery();
			if (rs.next() && rs.getInt(1) > 0) {
				return false; // trùng username hoặc email
			}

			ps.setString(1, username);
			ps.setString(2, email);
			ps.setString(3, avatar);
			ps.setInt(4, role);
			ps.setInt(5, id);
			ps.executeUpdate();
			return true;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}
	// kiểm tra tài khoản có tồn tại hay ko
	public String checkuser(String email) {
	    String sql = "SELECT token FROM users WHERE email = ?";
	    try (Connection conn = DBconnect.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        ps.setString(1, email);
	        ResultSet rs = ps.executeQuery();

	        if (rs.next()) {
	            String token = rs.getString("token");

	            if (token == null || token.isEmpty()) {
	                token = UUID.randomUUID().toString();  
	                updatetoken(email, token);
	            }
	            return token;
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    return null;
	}
	public void updatetoken(String email, String token) {
		String sql = "UPDATE users SET token = ? WHERE email = ?;";
		try(Connection conn = DBconnect.getConnection();PreparedStatement ps = conn.prepareStatement(sql)){
			ps.setString(1, token);
			ps.setString(2, email);
			ps.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	//đổi lại mật khẩu
	public boolean resetpass(String password,String token) {
		String sql = "UPDATE users SET password = ?, token = NULL WHERE token = ?;";
		try(Connection conn = DBconnect.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			String hash = BCrypt.hashpw(password, BCrypt.gensalt());// mã hóa
			ps.setString(1, hash);
			ps.setString(2, token);
			ps.executeUpdate();
			return true;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}




}
