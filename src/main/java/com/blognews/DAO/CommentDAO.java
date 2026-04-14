package com.blognews.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.blognews.model.Comment;
import com.blognews.model.Users;

public class CommentDAO {
	// lấy comment theo id bài viết
	public List<Comment> getcommentbyidarticle(int id_article, Integer user_id) {
		List<Comment> list = new ArrayList<>();
		String sql = """
			    SELECT 
			        c.id AS comment_id,
			        c.content,
			        c.parent_id,
			        c.created_at,
			        u.id AS user_id,
			        u.username,
			        u.avatar,
			        COUNT(cl.id) AS like_count,
			        MAX(CASE WHEN ? IS NOT NULL AND cl.user_id = ? THEN 1 ELSE 0 END) AS liked
			    FROM comments c
			    JOIN users u ON c.user_id = u.id
			    LEFT JOIN comment_likes cl ON c.id = cl.comment_id
			    WHERE c.article_id = ?
			    GROUP BY c.id, c.content, c.parent_id, c.created_at,
			             u.id, u.username, u.avatar
			    ORDER BY c.created_at ASC
			""";
		try (Connection conn = DBconnect.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			if (user_id == null) {
				ps.setNull(1, Types.INTEGER);
				ps.setNull(2, Types.INTEGER);
			}
			else {
				ps.setInt(1, user_id);
				ps.setInt(2, user_id);
			}
			ps.setInt(3, id_article);
			
			ResultSet rs = ps.executeQuery();
			while(rs.next()) {
				Comment c = new Comment();
	            c.setId(rs.getInt("comment_id"));
	            c.setContent(rs.getString("content"));
	            c.setParent_id(rs.getObject("parent_id", Integer.class));
	            c.setCreated_at(rs.getTimestamp("created_at"));
	            c.setLikeCount(rs.getInt("like_count"));
	            c.setLiked(rs.getInt("liked") == 1);

	            Users u = new Users(rs.getInt("user_id"), rs.getString("username"), null, null, rs.getString("avatar"), id_article, null, null);
	            c.setUsers(u);

	            list.add(c);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return list;
	}
	// THÊN COMMENT CHO BÀI VIẾT 
	public boolean postcomment(int user_id,int article_id,Integer parent_id,String content) {
		String sql = "INSERT INTO comments (article_id, user_id, content, parent_id) VALUES (?, ?, ?, ?);";
		try(Connection conn = DBconnect.getConnection();PreparedStatement ps = conn.prepareStatement(sql)) {
			if(parent_id == null) {
				ps.setNull(4, Types.INTEGER);
			}
			else {
				ps.setInt(4, parent_id);
			}
			ps.setInt(1, article_id);
			ps.setInt(2, user_id);
			ps.setString(3, content);
			ps.executeUpdate();
			return true;
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}
	//LIKE CHO BÀI VIẾT 
	public int toggleLike(int commentId, int userId) {

	    String check = "SELECT id FROM comment_likes WHERE comment_id=? AND user_id=?";
	    String insert = "INSERT INTO comment_likes(comment_id, user_id) VALUES(?,?)";
	    String delete = "DELETE FROM comment_likes WHERE comment_id=? AND user_id=?";
	    String count = "SELECT COUNT(*) FROM comment_likes WHERE comment_id=?";

	    try (Connection c = DBconnect.getConnection()) {

	        PreparedStatement ps = c.prepareStatement(check);
	        ps.setInt(1, commentId);
	        ps.setInt(2, userId);
	        ResultSet rs = ps.executeQuery();

	        if (rs.next()) {
	            ps = c.prepareStatement(delete);
	            ps.setInt(1, commentId);
	            ps.setInt(2, userId);
	            ps.executeUpdate();
	        } else {
	            ps = c.prepareStatement(insert);
	            ps.setInt(1, commentId);
	            ps.setInt(2, userId);
	            ps.executeUpdate();
	        }

	        ps = c.prepareStatement(count);
	        ps.setInt(1, commentId);
	        rs = ps.executeQuery();
	        rs.next();
	        return rs.getInt(1);

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    return 0;
	}

}
