package com.blognews.DAO;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.blognews.model.Article;
import com.blognews.utils.Blockadd;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;

public class ArticleDAO {
	//-------------------getallarticle-----------------------
	public List<Article> getAll() {
		List<Article> list = new ArrayList<>();

		String sql = """
				    SELECT
				        a.id, a.title, a.slug, a.thumbnail, a.content,
				        a.created_at, a.updated_at,a.views,
				        u.id AS author_id, u.username AS author_name,
				        GROUP_CONCAT(DISTINCT c.name) AS categories,
				        GROUP_CONCAT(DISTINCT ai.image_url) AS images
				    FROM article a
				    JOIN users u ON a.author_id = u.id
				    LEFT JOIN article_categories ac ON a.id = ac.article_id
				    LEFT JOIN categories c ON ac.category_id = c.id
				    LEFT JOIN article_images ai ON a.id = ai.article_id
				    GROUP BY a.id
				""";

		try (Connection conn = DBconnect.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {

				// categories
				List<String> categories = new ArrayList<>();
				String cateStr = rs.getString("categories");
				if (cateStr != null) {
					categories = Arrays.asList(cateStr.split(","));
				}
				List<Blockadd> block = displaycotent(rs.getInt("id"));
				ObjectMapper mapper = new ObjectMapper();
				String blockjson = mapper.writeValueAsString(block);
				String json = blockjson.replace("'", "&#39;"); // escape an toàn
				Article a = new Article(rs.getInt("id"), rs.getString("title"), rs.getString("slug"),
						rs.getString("thumbnail"), snipcontent(rs.getString("content")), rs.getInt("author_id"),
						rs.getString("author_name"), rs.getTimestamp("created_at"), rs.getTimestamp("updated_at"),
						categories, json,rs.getInt("views"));

				list.add(a);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return list;
	}

	// ----------Cắt chuỗi content -----
	protected String snipcontent(String content) {
		if (content == null)
			return "";
		if (content.length() <= 100)
			return content;
		return content.substring(0, 100) + "...";

	}

	//-------------------------GET CONTENT DISPLAY (class blook add)-----------------------
	public List<Blockadd> displaycotent(int id_article) {
		List<Blockadd> block = new ArrayList<>();
		String sql = " SELECT image_url, sort_order,description FROM article_images WHERE article_id = ? ORDER BY sort_order ";
		String sql1 = "SELECT content FROM article WHERE id = ?";
		try (Connection conn = DBconnect.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				PreparedStatement ps1 = conn.prepareStatement(sql1)) {
			ps.setInt(1, id_article);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				block.add(new Blockadd("image", null, rs.getString("image_url"), rs.getString("description"),
						rs.getInt("sort_order")));
			}
			ps1.setInt(1, id_article);
			ResultSet rs1 = ps1.executeQuery();
			while (rs1.next()) {
				String content = rs1.getString("content");
				String[] parts = content.split(";");
				for (int i = 0; i < parts.length; i++) {
					String p = parts[i].trim();
					// Tìm vị trí ( và )
					int open = p.lastIndexOf("(");
					int close = p.lastIndexOf(")");
					// Nếu không đúng định dạng thì bỏ qua
					if (open == -1 || close == -1 || close < open) {
						continue;
					}
					// Lấy số thứ tự
					String orderStr = p.substring(open + 1, close);

					int order = Integer.parseInt(orderStr);
					String text = p.substring(0, open).trim();

					block.add(new Blockadd("text", text, null, null, order));

				}
				sxarr(block);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return block;
	}

	// --------- sắp xếp lại mảng block ---------
	public void sxarr(List<Blockadd> arr) {

		for (int i = 0; i < arr.size() - 1; i++) {
			for (int j = i + 1; j < arr.size(); j++) {

				if (arr.get(i).getSort_oder() > arr.get(j).getSort_oder()) {

					// hoán đổi
					Blockadd temp = arr.get(i);
					arr.set(i, arr.get(j));
					arr.set(j, temp);
				}
			}
		}
	}

	//----------------POST 1 ARTICLE-----------
	public boolean addarticle(String title, List<String> thumbnailb, String conntent, int author_id, int[] category_id,
			List<String> description, List<Integer> sort) {
		String Sql = "INSERT INTO article(title, thumbnail, content, author_id) VALUES (?, ?, ?, ?)";
		String sqlImage = "INSERT INTO article_images(article_id, image_url, description, sort_order) "
				+ "VALUES (?, ?, ?, ?)";
		String sqlcategory = "INSERT INTO article_categories(article_id, category_id) VALUES (?, ?)";
		try (Connection conn = DBconnect.getConnection();
				PreparedStatement ps = conn.prepareStatement(Sql, Statement.RETURN_GENERATED_KEYS); // hãy trả về khóa
				// chính
				// (AUTO_INCREMENT)
				// mà DB vừa sinh ra
				PreparedStatement ps1 = conn.prepareStatement(sqlImage);
				PreparedStatement ps2 = conn.prepareStatement(sqlcategory);) {
			// them vào article
			ps.setString(1, title);
			if (thumbnailb.size() >= 1) {
				ps.setString(2, thumbnailb.get(0));
			} else if (thumbnailb.isEmpty()) {
				ps.setString(2, "null");
			}
			ps.setString(3, conntent);
			ps.setInt(4, author_id);
			ps.executeUpdate();

			ResultSet rs = ps.getGeneratedKeys();// lấy key mới tạo
			int id = 0;
			if (rs.next()) {
				id = rs.getInt(1);
			}
			// thêm các hình anh , mô tả
			if (thumbnailb.size() >= 1) {
				for (int i = 0; i < thumbnailb.size(); i++) {
					ps1.setInt(1, id);
					ps1.setString(2, thumbnailb.get(i));
					ps1.setString(3, description.get(i));
					ps1.setInt(4, sort.get(i));
					ps1.executeUpdate();
				}
			}
			// them vao danh muc
			if (category_id != null) {
				for (int i = 0; i < category_id.length; i++) {
					ps2.setInt(1, id);
					ps2.setInt(2, category_id[i]);
					ps2.executeUpdate();
				}
			}
			return true;

		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}

	// ----------XÓA 1 BÀI VIẾT -------------------
	public boolean delarticle(int id) {
		String sql3 = "DELETE FROM article WHERE id = ?";
		String sql1 = "DELETE FROM article_images WHERE article_id = ?";
		String sql2 = "DELETE FROM article_categories WHERE article_id = ?";
		try (Connection conn = DBconnect.getConnection();
				PreparedStatement ps1 = conn.prepareStatement(sql1);
				PreparedStatement ps2 = conn.prepareStatement(sql2);
				PreparedStatement ps3 = conn.prepareStatement(sql3);) {
			ps1.setInt(1, id);
			ps2.setInt(1, id);
			ps3.setInt(1, id);
			ps1.executeUpdate();
			ps2.executeUpdate();
			ps3.executeUpdate();
			return true;
		} catch (

				Exception e) {
			e.printStackTrace();
		}
		return false;

	}

	// ---------LẤY CHI TIẾT BÀI VIẾT THEO ID------------
	public Article getarticleid(int id) {
		String sql = """
				SELECT
				    a.id, a.title, a.slug, a.thumbnail, a.content,
				    a.created_at, a.updated_at,a.views,
				    u.id AS author_id, u.username AS author_name,
				    GROUP_CONCAT(DISTINCT c.name) AS categories,
				    GROUP_CONCAT(DISTINCT ai.image_url) AS images
				FROM article a
				JOIN users u ON a.author_id = u.id
				LEFT JOIN article_categories ac ON a.id = ac.article_id
				LEFT JOIN categories c ON ac.category_id = c.id
				LEFT JOIN article_images ai ON a.id = ai.article_id
				WHERE a.id = ?
				GROUP BY
				    a.id, a.title, a.slug, a.thumbnail, a.content,
				    a.created_at, a.updated_at,
				    u.id, u.username
				""";
		addviews(id);
		try (Connection conn = DBconnect.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {

				// categories
				List<String> categories = new ArrayList<>();
				String cateStr = rs.getString("categories");
				if (cateStr != null) {
					categories = Arrays.asList(cateStr.split(","));
				}
				List<Blockadd> block = displaycotent(rs.getInt("id"));
				ObjectMapper mapper = new ObjectMapper();
				String blockjson = mapper.writeValueAsString(block);
				String json = blockjson.replace("'", "&#39;"); // escape an toàn
				Article a = new Article(rs.getInt("id"), rs.getString("title"), rs.getString("slug"),
						rs.getString("thumbnail"), snipcontent(rs.getString("content")), rs.getInt("author_id"),
						rs.getString("author_name"), rs.getTimestamp("created_at"), rs.getTimestamp("updated_at"),
						categories, json,rs.getInt("views"));
				return a;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	// --------LẤY CÁC BÀI VIẾT THEO DANH MỤC ---------
	public List<Article> getarticlebyidcategory(int id) {
		String sql = """
				     SELECT
				        a.id, a.title, a.slug, a.thumbnail, a.content,
				        a.created_at, a.updated_at,a.views,
				        u.id AS author_id, u.username AS author_name,
				        GROUP_CONCAT(DISTINCT c.name) AS categories,
				        GROUP_CONCAT(DISTINCT ai.image_url) AS images
				    FROM article a
				    JOIN users u ON a.author_id = u.id
				    LEFT JOIN article_categories ac ON a.id = ac.article_id
				    LEFT JOIN categories c ON ac.category_id = c.id
				    LEFT JOIN article_images ai ON a.id = ai.article_id
				    WHERE ac.category_id = ?
				    GROUP BY a.id
				    ORDER BY a.created_at DESC
				""";
		List<Article> list = new ArrayList<>();
		try (Connection conn = DBconnect.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {

				// categories
				List<String> categories = new ArrayList<>();
				String cateStr = rs.getString("categories");
				if (cateStr != null) {
					categories = Arrays.asList(cateStr.split(","));
				}
				List<Blockadd> block = displaycotent(rs.getInt("id"));
				ObjectMapper mapper = new ObjectMapper();
				String blockjson = mapper.writeValueAsString(block);
				String json = blockjson.replace("'", "&#39;"); // escape an toàn
				Article a = new Article(rs.getInt("id"), rs.getString("title"), rs.getString("slug"),
						rs.getString("thumbnail"), snipcontent(rs.getString("content")), rs.getInt("author_id"),
						rs.getString("author_name"), rs.getTimestamp("created_at"), rs.getTimestamp("updated_at"),
						categories, json, rs.getInt("views"));

				list.add(a);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return list;
	}

	public int findidbyslug(String path) {
		String slug = path.substring(1);
		String sql = "SELECT id FROM categories WHERE slug = ? LIMIT 1";
		int id = 0;
		try (Connection conn = DBconnect.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, slug);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				id = rs.getInt("id");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return id;
	}
	//----------LẤY BÀI VIẾT THEO ID USER------------------
	public List<Article> getarticlebyidauthor(int id_user){
		String sql = """
				    SELECT
				        a.id, a.title, a.slug, a.thumbnail, a.content,
				        a.created_at, a.updated_at,a.views,
				        u.id AS author_id, u.username AS author_name,
				        GROUP_CONCAT(DISTINCT c.name) AS categories,
				        GROUP_CONCAT(DISTINCT ai.image_url) AS images
				    FROM article a
				    JOIN users u ON a.author_id = u.id
				    LEFT JOIN article_categories ac ON a.id = ac.article_id
				    LEFT JOIN categories c ON ac.category_id = c.id
				    LEFT JOIN article_images ai ON a.id = ai.article_id
				    WHERE a.author_id = ?
				    GROUP BY a.id
				    ORDER BY a.created_at DESC
				""";
		List<Article> list = new ArrayList<>();
		try(Connection conn = DBconnect.getConnection();PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, id_user);
			ResultSet rs = ps.executeQuery();

			while (rs.next()) {

				// categories
				List<String> categories = new ArrayList<>();
				String cateStr = rs.getString("categories");
				if (cateStr != null) {
					categories = Arrays.asList(cateStr.split(","));
				}
				List<Blockadd> block = displaycotent(rs.getInt("id"));
				ObjectMapper mapper = new ObjectMapper();
				String blockjson = mapper.writeValueAsString(block);
				String json = blockjson.replace("'", "&#39;"); // escape an toàn
				Article a = new Article(rs.getInt("id"), rs.getString("title"), rs.getString("slug"),
						rs.getString("thumbnail"), snipcontent(rs.getString("content")), rs.getInt("author_id"),
						rs.getString("author_name"), rs.getTimestamp("created_at"), rs.getTimestamp("updated_at"),
						categories, json,rs.getInt("views"));

				list.add(a);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return list;

	}
	//đếm số lượng xem bài viết
	public void addviews (int id) {
		String Sql = "UPDATE article SET views = views + 1 WHERE id = ?;";
		try(Connection conn = DBconnect.getConnection(); PreparedStatement ps = conn.prepareStatement(Sql)) {
			ps.setInt(1, id);
			ps.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	// bài viết đề xuất theo tháng năm
	public List<Article> latestnews(List<Article> list){
		int month = LocalDate.now().getMonthValue();
		int year = LocalDate.now().getYear();
		int a = list.size() - 1;
		while(a >= 0) {
			int nam =  list.get(a).getCreated_at().toLocalDateTime().getYear();
			int thang = list.get(a).getCreated_at().toLocalDateTime().getMonthValue();
			if(year != nam || month != thang) {
				list.remove(a);
			}
			a--;
		}
		return list;
	}
	// 5 bài viết có lượt xem cao nhất
	public List<Article> topviews(List<Article> list){
		List<Article> listtop = new ArrayList<Article>();
		ArrayList<Integer> arr = new ArrayList<>();
		for(int i = 0;i < list.size(); i++ ) {
			arr.add(list.get(i).getViews());
		}
		if(list.size() >= 5) {

			for(int j = 0;j < 5; j++) {
				
				int x = max(arr);
				if(arr.get(x) == -1) {
					break;
				}
				listtop.add(list.get(x));
				arr.set(x, -1);
			}
		}
		else {
			for(int j = 0;j < list.size(); j++) {
				listtop.add(list.get(j));
			}	
		}
		return listtop;
	}
	//tìm số lớn nhất trong mảng nằm phần tử thứ bn trong mảng
	public int max(ArrayList<Integer> arr) {
		int max = arr.get(0);
		int st = 0;

		for(int i = 1 ; i < arr.size();i++ ) {
			if(max < arr.get(i)) {
				max = arr.get(i);
				st = i;
			}
		}
		return st;

	}
	
	//tìm kiếm theo key
	public List<Article> listarticle(String key){
		List<Article> list = new ArrayList<>();
		List<Article> listseach = new ArrayList<>();
		list = getAll();
		
		if (key == null) {
			return list;
		}
		String keyword = key.toLowerCase();
		for(Article a : list) {
			String name = a.getTitle().toLowerCase();
			if(name.contains(keyword)) {
				listseach.add(a);
			}
		}
		return listseach;
	}
}
