package com.blognews.controller;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Properties;

// ✅ MAIL (QUAN TRỌNG)
import javax.mail.*;
import javax.mail.internet.*;

// ✅ SERVLET
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;

// ✅ DAO + MODEL
import com.blognews.DAO.ArticleDAO;
import com.blognews.DAO.CategoriesDAO;
import com.blognews.DAO.CommentDAO;
import com.blognews.DAO.UsersDAO;
import com.blognews.model.Article;
import com.blognews.model.Categories;
import com.blognews.model.Comment;
import com.blognews.model.Users;

// ✅ UTIL
import com.blognews.utils.Blockadd;
import com.blognews.utils.WeatherApi;

// ✅ JSON
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.github.cdimascio.dotenv.Dotenv;

@MultipartConfig(
		fileSizeThreshold = 1024 * 1024,
		maxFileSize = 1024 * 1024 * 15,
		maxRequestSize = 1024 * 1024 * 50
		)
@WebServlet(urlPatterns = { "/home", "/register", "/addarticle", "/article/add", "/login", "/logout", "/article","/search",
		"/category/*", "/comment", "/comment-like", "/my-posts", "/load-comments","/delete","/login-google","/forgot-password","/reset-password"})
public class Homecontroller extends HttpServlet {
	private static final long serialVersionUID = -823237875387885574L;
	private static final String UPLOAD_DIR = "D:/java/image/article";
	private static final Dotenv dotenv = Dotenv.load();
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		HttpSession session = request.getSession(false);

		if (request.getServletPath().equals("/register")) {
			request.getRequestDispatcher("/views/home/register.jsp").forward(request, response);
			return;
		}
		if (request.getServletPath().equals("/home")) {
			getapiweather(request, response);
			gethome(request, response);
			return;
		}
		if (request.getServletPath().equals("/login-google")) {
			logingoogle(request, response);
			return;
		}
		if (request.getServletPath().equals("/addarticle")) {
			if (session != null) {
				getarticle(request, response);
				return;
			}
			if (session == null) {
				response.sendRedirect(request.getContextPath() + "/login");
				return;
			}
		}
		if (request.getServletPath().equals("/login")) {
			RequestDispatcher rs = request.getRequestDispatcher("/views/home/login1.jsp");
			rs.forward(request, response);
			return;
		}
		if (request.getServletPath().equals("/logout")) {
			logout(request, response);
			return;
		}
		if (request.getServletPath().equals("/article")) {
			getidarticle(request, response);
			return;
		}
		if (request.getServletPath().equals("/category")) {
			getarticlebyidcategory(request, response);
			return;
		}
		if(request.getServletPath().equals("/my-posts" )) {
			getarticlebyiduser(request, response);
			return;
		}
		if (request.getServletPath().equals("/load-comments")) {
			loadComments(request, response);
			return;
		}
		if(request.getServletPath().equals("/forgot-password")) {
			getfogotpass(request, response);
			return;
		}
		if(request.getServletPath().equals("/reset-password")) {
			getresetpass(request, response);
			return;
		}
		//tìm kiếm
		if(request.getServletPath().equals("/search")) {
			findkeyword(request, response);
			return;
		}


	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		if (request.getServletPath().equals("/register")) {
			register(request, response);
			return;
		} else if (request.getServletPath().equals("/article/add")) {
			addarticle(request, response);
			return;
		} else if (request.getServletPath().equals("/login")) {
			login(request, response);
			return;
		} else if (request.getServletPath().equals("/comment")) {
			addcomment(request, response);
			return;
		}
		else if (request.getServletPath().equals("/comment-like")) {
			likecomment(request, response);
			return;
		}
		else if (request.getServletPath().equals("/delete")) {
			del1article(request, response);
			return;
		}
		else if (request.getServletPath().equals("/forgot-password")) {
			forgotpass(request, response);
			return;
		}
		//dag làm
		else if (request.getServletPath().equals("/reset-password")) {
			doipass(request, response);
			return;
		}
	}

	protected void doPut(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

	}

	protected void doDelete(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

	}
	//-------------openweather API-----------------------
	protected void getapiweather(HttpServletRequest request,
			HttpServletResponse response)
					throws ServletException, IOException {

		ServletContext context = getServletContext();
		// lấy dữ liệu đã lưu trong application
		WeatherApi weather = (WeatherApi) context.getAttribute("weather");
		// nếu chưa có thì gọi API
		if (weather == null) {
			String city = "Hanoi";
			Dotenv dotenv = Dotenv.load();
			String apikey = dotenv.get("api_key");

			String url = "https://api.openweathermap.org/data/2.5/weather?q="
					+ city + "&appid=" + apikey + "&units=metric&lang=vi";
			URL apiurl = new URL(url);
			HttpURLConnection conn = (HttpURLConnection) apiurl.openConnection();
			conn.setRequestMethod("GET");
			BufferedReader reader = new BufferedReader(
					new InputStreamReader(conn.getInputStream()));
			String line;
			StringBuilder result = new StringBuilder();
			while ((line = reader.readLine()) != null) {
				result.append(line);
			}
			reader.close();
			String json = result.toString();
			// nhiệt độ
			String temp = splitstring(json, "\"temp\":", ",");
			// mô tả
			String description = splitstring(json, "\"description\":\"", "\"");
			// icon
			String icon = splitstring(json, "\"icon\":\"", "\"");
			weather = new WeatherApi(temp, description, icon);
			// lưu vào application scope
			context.setAttribute("weather", weather);
		}

		// gửi sang JSP
		request.setAttribute("weather", weather);
	}
	//cắt chuỗi(data,chuỗi bắt đầu , ký tự kết thúc )
	protected String splitstring(String data,String start,String end) {
		int start1 = data.indexOf(start) + start.length();
		int end1 = data.indexOf(end, start1);
		return data.substring(start1,end1);
	}
	// --------------------Get Home----------------------
	protected void gethome(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.removeAttribute("kq");
			session.removeAttribute("kq1");
		}
		getdata(request, response);
		RequestDispatcher rs = request.getRequestDispatcher("/views/home/index.jsp");
		rs.forward(request, response);
	}

	// ----------------get data index--------------
	protected void getdata(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		CategoriesDAO dao = new CategoriesDAO();
		ArticleDAO dao1 = new ArticleDAO();
		List<Article> list1 = dao1.getAll();
		List<Article> today = dao1.latestnews(dao1.getAll());
		List<Article> topviews = dao1.topviews(dao1.getAll());
		List<Categories> list = dao.getall();
		request.setAttribute("topviews", topviews);
		request.setAttribute("latestnews", today);
		request.setAttribute("article", list1);
		request.setAttribute("category", list);
	}

	// -----------đăng xuất--------
	protected void logout(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.invalidate();
		}
		response.sendRedirect(request.getContextPath() + "/home");
	}

	// ---------LẤY CHI TIẾT BÀI VIẾT THEO ID-----------
	protected void getidarticle(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		ArticleDAO dao = new ArticleDAO();
		getdata(request, response);
		String a = request.getParameter("id");
		int id = Integer.parseInt(a);
		Article ar = dao.getarticleid(id);
		request.setAttribute("articleid", ar);
		getcommetidarticle(request, response);
		RequestDispatcher rs = request.getRequestDispatcher("/views/home/detail.jsp");
		rs.forward(request, response);
	}

	// --------------------------------ĐĂNG KÝ ---------------------
	protected void register(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		UsersDAO dao = new UsersDAO();
		request.setCharacterEncoding("UTF-8");
		String username = request.getParameter("username");
		String password = request.getParameter("password");
		String email = request.getParameter("email");
		String avatar = "user.png";

		if (username == null || password == null || email == null) {
			request.setAttribute("kq1", "username password không được trống");
			RequestDispatcher rd = request.getRequestDispatcher("/views/home/register.jsp");
			rd.forward(request, response);
			return;
		} else if (dao.register(username, password, email, avatar) == -1) {
			request.setAttribute("kq1", "email và password đã tồn tại");
			RequestDispatcher rd = request.getRequestDispatcher("/views/home/register.jsp");
			rd.forward(request, response);
			return;
		} else if (dao.register(username, password, email, avatar) == -2) {
			request.setAttribute("kq1", "lỗi server");
			RequestDispatcher rd = request.getRequestDispatcher("/views/home/register.jsp");
			rd.forward(request, response);
			return;
		} else {

			String a = "đăng ký thành công !!!!!";
			request.setAttribute("kq", a);
			RequestDispatcher rs = request.getRequestDispatcher("/views/home/login1.jsp");
			//response.sendRedirect(request.getContextPath() + "/login");

			rs.forward(request, response);

		}

	}

	// ---------get "/article"---------------
	protected void getarticle(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		CategoriesDAO dao = new CategoriesDAO();
		List<Categories> list = dao.getall();
		request.setAttribute("cate", list);
		RequestDispatcher rs = request.getRequestDispatcher("/views/home/addarticle.jsp");
		rs.forward(request, response);
	}

	// --------lấy bài viết theo id danh mục--------
	protected void getarticlebyidcategory(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		ArticleDAO dao = new ArticleDAO();
		CategoriesDAO dao1 = new CategoriesDAO();
		int id = dao.findidbyslug(request.getPathInfo());
		List<Article> list = dao.getarticlebyidcategory(id);
		List<Article> list1 = new ArrayList<>(list);
		List<Article> today = dao.latestnews(list1);
		List<Article> topviews = dao.topviews(dao.getarticlebyidcategory(id));
		request.removeAttribute("topviews");
		request.removeAttribute("latestnews");

		request.setAttribute("latestnews", today);
		request.setAttribute("topviews", topviews);

		request.setAttribute("category", dao1.getall());
		request.removeAttribute("article");
		request.setAttribute("article", list);
		RequestDispatcher rs = request.getRequestDispatcher("/views/home/index.jsp");
		rs.forward(request, response);
	}

	// ---------ADD ARTICLE--------------
	protected void addarticle(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		ArticleDAO dao = new ArticleDAO();
		request.setCharacterEncoding("UTF-8");
		HttpSession session = request.getSession(false);
		session.removeAttribute("kq1");
		session.removeAttribute("kq");
		// danh sach id danh mục
		String[] idca = request.getParameterValues("category_id");

		if (idca == null) {
			session.setAttribute("kq1", "Vui lòng chọn danh mục");
			response.sendRedirect(request.getContextPath() + "/addarticle");
			return;
		}
		int[] id_category = doi(idca);

		// id nguoi tạo
		Users us = (Users) session.getAttribute("user");
		int id_author = us.getId();

		// lấy tiêu đề
		String title = request.getParameter("title");
		if (title.isEmpty()) {
			session.setAttribute("kq1", "Không để trống tiêu đề");
			response.sendRedirect(request.getContextPath() + "/addarticle");
			return;
		}

		String data = request.getParameter("content");
		if (data == null) {
			session.setAttribute("kq1", "vui lòng thêm nội dung cho bài viết");
			response.sendRedirect(request.getContextPath() + "/addarticle");
			return;
		}
		ObjectMapper mapper = new ObjectMapper();
		// taoj lisst tu json daytata
		List<Blockadd> block = mapper.readValue(data, new TypeReference<List<Blockadd>>() {
		});
		// lấy content và img
		String conntent = "";
		List<String> thumbnail = new ArrayList<>();
		List<String> des = new ArrayList<>();
		List<Integer> sort = new ArrayList<>();
		for (int i = 0; i < block.size(); i++) {
			if (block.get(i).getType().equals("text")) {
				conntent = conntent + block.get(i).getValue() + "(" + i + ")" + ";";
			}
			if (block.get(i).getType().equals("image")) {
				thumbnail.add(handleBase64Image(block.get(i).getSrc()));
				des.add(block.get(i).getDesc());
				sort.add(i);
			}

		}
		if (conntent.length() <= 1) {
			session.setAttribute("kq1", "Nội dung không được để trống");
			response.sendRedirect(request.getContextPath() + "/addarticle");
			return;
		}

		if (dao.addarticle(title, thumbnail, conntent, id_author, id_category, des, sort)) {
			session.setAttribute("kq", "Tạo bài viết thành công");
			response.sendRedirect(request.getContextPath() + "/addarticle");
			return;
		} else
			session.setAttribute("kq1", "Tạo bài viết không thành công");
		response.sendRedirect(request.getContextPath() + "/addarticle");

	}

	// -----dổi chuỗi String qua int
	protected int[] doi(String arr[]) {
		int[] id = new int[arr.length];
		for (int i = 0; i < arr.length; i++) {
			id[i] = Integer.parseInt(arr[i]);
		}
		return id;
	}

	// ------------ĐĂNG NHẬP----------------
	protected void login(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		UsersDAO dao = new UsersDAO();
		request.setCharacterEncoding("UTF-8");
		String email = request.getParameter("email");
		String password = request.getParameter("password");

		if (email == null || password == null) {
			request.setAttribute("kq", "không de pass hoặc username bị trống");
			RequestDispatcher rs = request.getRequestDispatcher("/views/home/login1.jsp");
			rs.forward(request, response);
			return;
		} else {
			Users us = dao.login(email, password);
			if (us == null) {
				request.setAttribute("kq", "tài khaonr mật khẩu bị sai");
				RequestDispatcher rs = request.getRequestDispatcher("/views/home/login1.jsp");
				rs.forward(request, response);
				return;
			} else {
				// ✅ LOGIN THÀNH CÔNG → LƯU SESSION
				HttpSession session = request.getSession();
				session.setAttribute("user", us);

				// redirect để tránh submit lại form
				response.sendRedirect(request.getContextPath() + "/");
			}
		}
	}

	// ---------LẤY COMMENT CHO CÁC BÀI VIẾT---------------
	protected void getcommetidarticle(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		CommentDAO dao = new CommentDAO();
		List<Comment> list = new ArrayList<>();
		Article ar = (Article) request.getAttribute("articleid");
		Integer id_user = ar.getAuthor_id();
		int id_articlle = ar.getId();
		list = dao.getcommentbyidarticle(id_articlle, id_user);
		request.setAttribute("comments", list);
		//			RequestDispatcher rs = request.getRequestDispatcher("/views/home/detail.jsp");
		//			rs.forward(request, response);
	}
	// -------load comment ------------
	private void loadComments(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		int articleId = Integer.parseInt(request.getParameter("articleId"));
		Integer userId = null;
		Users user = (Users) request.getSession().getAttribute("user");
		if (user != null) {
			userId = user.getId();
		}

		CommentDAO dao = new CommentDAO();
		List<Comment> list = dao.getcommentbyidarticle(articleId, userId);

		request.setAttribute("comments", list);

		request.getRequestDispatcher("/views/home/comment-list.jsp")
		.forward(request, response);
	}

	// --------THÊM COMMENT CHO BÀI VIẾT---------
	protected void addcomment(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		CommentDAO dao = new CommentDAO();
		request.setCharacterEncoding("UTF-8");
		HttpSession session = request.getSession(false);
		Users us = (Users) session.getAttribute("user");
		int id_user = us.getId();
		int id = Integer.parseInt(request.getParameter("articleId"));
		String content = request.getParameter("content");
		Integer parent_id = request.getParameter("parentId") == null ? null : Integer.parseInt(request.getParameter("parentId"));

		if (dao.postcomment(id_user, id, parent_id, content)) {
			session.setAttribute("kq", "Tạo comment thành công");
			response.sendRedirect(request.getContextPath() + "/article?id=" + id);
			return;
		} else {
			session.setAttribute("kq1", "Tạo comment không thành công");
			response.sendRedirect(request.getContextPath() + "/article?id=" + id);
			return;
		}

	}
	// -----------LIKE COMMENT BÀI VIẾT -----------
	protected void likecomment(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		response.setContentType("application/json");
		PrintWriter out = response.getWriter();

		Users user = (Users) request.getSession().getAttribute("user");
		if (user == null) {
			out.print("{\"success\":false}");
			return;
		}

		int commentId = Integer.parseInt(request.getParameter("commentId"));

		CommentDAO dao = new CommentDAO();
		int likeCount = dao.toggleLike(commentId, user.getId());

		out.print("{\"success\":true,\"likeCount\":" + likeCount + "}");
	}
	//----------LẤY BÀI VIẾT THEO ID USER--------
	protected void getarticlebyiduser(HttpServletRequest request,HttpServletResponse response) throws ServletException,IOException{
		ArticleDAO dao = new ArticleDAO();
		HttpSession session = request.getSession(false);
		if(session == null) {
			response.sendRedirect(request.getContextPath() + "/login");
			return;
		}
		Users us = (Users) session.getAttribute("user");
		int id = us.getId();
		List<Article> list = new ArrayList<>();
		list = dao.getarticlebyidauthor(id);
		request.setAttribute("article", list);
		RequestDispatcher ds = request.getRequestDispatcher("/views/home/articlebyid.jsp");
		ds.forward(request, response);
	}

	// ***********************************************************************
	// ----------------------UPLOAD BASE64-------------------
	protected String handleBase64Image(String base64) throws IOException {

		if (base64 == null || !base64.startsWith("data:image")) {
			return null;
		}

		// Tách meta và data
		String[] parts = base64.split(",");
		if (parts.length != 2) {
			return null;
		}

		String meta = parts[0]; // data:image/png;base64
		String data = parts[1];

		// Lấy mime type
		String mime = meta.split(":")[1].split(";")[0]; // image/png
		String ext = mime.split("/")[1]; // png

		// Decode base64
		byte[] imageBytes = Base64.getDecoder().decode(data);

		// Giới hạn dung lượng (5MB)
		if (imageBytes.length > 5 * 1024 * 1024) {
			throw new IOException("Ảnh quá lớn");
		}

		// Tên file
		String fileName = System.currentTimeMillis() + "." + ext;

		// Thư mục lưu ảnh
		String uploadDir = "D:/java/image/article";
		File dir = new File(uploadDir);
		if (!dir.exists())
			dir.mkdirs();

		// Ghi file
		FileOutputStream fos = new FileOutputStream(uploadDir + File.separator + fileName);
		fos.write(imageBytes);
		fos.close();

		// Trả về đường dẫn để lưu DB
		return fileName;
	}

	// ***********************************************************************
	// -----------------------UPLOAD FILE-------------------
	protected String upload(Part file) throws IOException {
		if (file == null || file.getSize() == 0) {
			return null;
		}
		// Lấy tên file gốc (an toàn)
		String originalName = Paths.get(file.getSubmittedFileName()).getFileName().toString();
		// Đổi tên tránh trùng
		String fileName = System.currentTimeMillis() + "_" + originalName;
		// Thư mục lưu ảnh (ngoài project)
		String uploadDir = "D:/java/image/users";
		File dir = new File(uploadDir);
		if (!dir.exists())
			dir.mkdirs();

		// Lưu file
		String savePath = uploadDir + File.separator + fileName;
		file.write(savePath);
		return fileName;
	}
	// ************************************************************************
	//-----thêm defaulf avatar
	protected String uploadFromPath(String sourcePath) throws IOException {

		File sourceFile = new File(sourcePath);
		if (!sourceFile.exists()) {
			return null;
		}

		// Lấy tên file gốc
		String originalName = sourceFile.getName();

		// Đổi tên tránh trùng
		String fileName = System.currentTimeMillis() + "_" + originalName;

		// Thư mục lưu ảnh
		String uploadDir = "D:/java/image/users";
		File dir = new File(uploadDir);
		if (!dir.exists()) {
			dir.mkdirs();
		}

		// Đường dẫn đích
		File destFile = new File(uploadDir + File.separator + fileName);

		// COPY FILE
		Files.copy(
				sourceFile.toPath(),
				destFile.toPath(),
				StandardCopyOption.REPLACE_EXISTING
				);

		return fileName;
	}

	// ************************************************************************
	// -------hiển thị ảnh ------------------------
	protected void display(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// Lấy phần đường dẫn sau /upload/
		String fileName = request.getPathInfo(); // ví dụ: /1765882586005_iphone-16-pro-max-6.webp
		if (fileName == null) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}

		// Xóa dấu '/' đầu
		if (fileName.startsWith("/"))
			fileName = fileName.substring(1);

		// Tạo File thực tế trên ổ đĩa
		File file = new File(UPLOAD_DIR, fileName);
		if (!file.exists() || file.isDirectory()) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}

		// Thiết lập MIME type
		String mimeType = getServletContext().getMimeType(file.getName());
		if (mimeType == null)
			mimeType = "application/octet-stream";
		response.setContentType(mimeType);
		response.setContentLengthLong(file.length());

		// Gửi file về trình duyệt
		Files.copy(file.toPath(), response.getOutputStream());
	}
	//xóa bài viết của 1 user
	public void del1article(HttpServletRequest request,HttpServletResponse response) throws IOException,ServletException{
		HttpSession session = request.getSession(false);
		ArticleDAO dao = new ArticleDAO();
		if(session == null) {
			response.sendRedirect(request.getContextPath() + "/login");
			return;
		}

		String id = request.getParameter("id");
		int a = Integer.parseInt(id);
		session.removeAttribute("kq");
		session.removeAttribute("kq1");
		if (dao.delarticle(a)) {
			session.setAttribute("kq", "xóa thành công");
			response.sendRedirect(request.getContextPath() + "/my-posts");
			return;
		} else {
			session.setAttribute("kq1", "xóa không thành công");
			response.sendRedirect(request.getContextPath() + "/my-posts");
		}



	}
	//đăng nhập bằng google
	public void logingoogle(HttpServletRequest request, HttpServletResponse response) throws IOException,ServletException {
		UsersDAO dao = new UsersDAO();
		String code = request.getParameter("code");

		// Nếu chưa đăng nhập Google
		if (code == null) {
			Dotenv dotenv = Dotenv.load();
			
			String clientId = dotenv.get("client_id");

			String redirectUri = request.getScheme() + "://"
					+ request.getServerName() + ":"
					+ request.getServerPort()
					+ request.getContextPath() + "/login-google";

			String googleURL =
					"https://accounts.google.com/o/oauth2/v2/auth?"
							+ "client_id=" + clientId
							+ "&redirect_uri=" + redirectUri
							+ "&response_type=code"
							+ "&scope=email%20profile";

			response.sendRedirect(googleURL);
			return;
		}

		//lấy token qua code 
		String token = getAccessToken(code);

		//dùng token lây thông tin user
		String user =  getUserInfo(token);


		//cắt thông tin user để lưu vaod data và đăng nhập
		String email = splitstring(user,"\"email\": \"", "\"");
		String name  = splitstring(user,"\"name\": \"", "\"");
		//lưu tk
		dao.register(name, email, email,"user.png");
		//đăng nhập
		Users us = dao.login(email, email);
		if (us == null) {
			request.setAttribute("kq", "tài khaonr mật khẩu bị sai");
			RequestDispatcher rs = request.getRequestDispatcher("/views/home/login1.jsp");
			rs.forward(request, response);
			return;
		} else {
			// ✅ LOGIN THÀNH CÔNG → LƯU SESSION
			HttpSession session = request.getSession();
			session.setAttribute("user", us);

			// redirect để tránh submit lại form
			response.sendRedirect(request.getContextPath() + "/");
		}

	}
	//lấy token
	public String getAccessToken(String code) throws IOException {
		
		String clientId = dotenv.get("client_id");
		String clientSecret = dotenv.get("clientSecret");

		String redirectUri = "http://localhost:8080/login-google";

		String params =
				"code=" + code +
				"&client_id=" + clientId +
				"&client_secret=" + clientSecret +
				"&redirect_uri=" + redirectUri +
				"&grant_type=authorization_code";

		URL url = new URL("https://oauth2.googleapis.com/token");

		HttpURLConnection conn = (HttpURLConnection) url.openConnection();
		conn.setRequestMethod("POST");
		conn.setDoOutput(true);

		OutputStreamWriter writer = new OutputStreamWriter(conn.getOutputStream());
		writer.write(params);
		writer.flush();

		BufferedReader reader = new BufferedReader(
				new InputStreamReader(conn.getInputStream()));

		String line;
		String response = "";

		while ((line = reader.readLine()) != null) {
			response += line;
		}

		reader.close();

		// lấy access_token từ JSON
		String accessToken = response.split("\"access_token\": \"")[1]
				.split("\"")[0];

		return accessToken;
	}
	//lấy tông tin user

	public String getUserInfo(String accessToken) throws IOException {

		URL url = new URL(
				"https://www.googleapis.com/oauth2/v2/userinfo?access_token=" + accessToken
				);

		HttpURLConnection conn = (HttpURLConnection) url.openConnection();
		conn.setRequestMethod("GET");

		BufferedReader reader = new BufferedReader(
				new InputStreamReader(conn.getInputStream()));

		String line;
		String response = "";

		while ((line = reader.readLine()) != null) {
			response += line;
		}

		reader.close();

		return response;
	}
	//gọi trang forgotpass
	public void getfogotpass(HttpServletRequest request,HttpServletResponse response) throws IOException,ServletException {
		request.getRequestDispatcher("/views/home/forgot-password.jsp").forward(request, response);
	}
	//reset passs
	public void getresetpass(HttpServletRequest request,HttpServletResponse response) throws IOException,ServletException {
		String token = request.getParameter("token");
		request.setAttribute("token", token);
		request.getRequestDispatcher("/views/home/reset-password.jsp").forward(request, response);
	}
	//kiểm tra nhập mail
	public void forgotpass(HttpServletRequest request,HttpServletResponse response) throws IOException,ServletException {
		UsersDAO dao = new UsersDAO();
		String email = request.getParameter("email");
		request.removeAttribute("error");
		request.removeAttribute("success");
		String token = dao.checkuser(email);
		if (token == null || token.isEmpty()) {
			request.setAttribute("error", "mail ko tồn tại");
			request.getRequestDispatcher("/views/home/forgot-password.jsp").forward(request, response);
		}
		else {
			String baseUrl = request.getRequestURL().toString()
					.replace(request.getServletPath(), "");
			String url = baseUrl + "/reset-password?token=" + token;
			String subject = "Reset password";
			sendEmail(email, subject, url);
			request.setAttribute("success", "kiem tra mail của bạn");
			request.getRequestDispatcher("/views/home/forgot-password.jsp").forward(request, response);
		}
	}
	//doi pass
	public void doipass(HttpServletRequest request,HttpServletResponse response) throws IOException,ServletException{
		UsersDAO dao = new UsersDAO();
		String pass = request.getParameter("password");
		String token = request.getParameter("token");
		System.out.println(pass);
		System.out.println(token);
		dao.resetpass(pass, token);
		response.sendRedirect(request.getContextPath() + "/home");
	}

	//gửi mail
	public void sendEmail(String to, String subject, String content) {

		final String from = dotenv.get("mail");
		final String password = dotenv.get("passapp"); // App Password

		Properties props = new Properties();
		props.put("mail.smtp.host", "smtp.gmail.com");
		props.put("mail.smtp.port", "587");
		props.put("mail.smtp.auth", "true");
		props.put("mail.smtp.starttls.enable", "true");

		Session session = Session.getInstance(props,
				new Authenticator() {
			protected PasswordAuthentication getPasswordAuthentication() {
				return new PasswordAuthentication(from, password);
			}
		});

		try {
			Message message = new MimeMessage(session);
			message.setFrom(new InternetAddress(from, "BLOGNEWS")); // tên hiển thị
			message.setRecipients(Message.RecipientType.TO,
					InternetAddress.parse(to));

			message.setSubject(subject);
			// 👉 Gửi HTML + hỗ trợ tiếng Việt
			message.setContent(content, "text/html; charset=UTF-8");

			Transport.send(message);

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	//tìm kiếm 
	public void findkeyword(HttpServletRequest request,HttpServletResponse response) throws IOException,ServletException{
		ArticleDAO dao = new ArticleDAO();
		String key = request.getParameter("keyword");
		List<Article> list = new ArrayList<>();
		list = dao.listarticle(key);
		request.setAttribute("article",list);
		RequestDispatcher rs = request.getRequestDispatcher("/views/home/seach.jsp");
		rs.forward(request, response);
	}



}
