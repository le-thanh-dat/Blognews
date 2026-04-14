package com.blognews.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;

import com.blognews.DAO.ArticleDAO;
import com.blognews.DAO.CategoriesDAO;
import com.blognews.DAO.RolesDAO;
import com.blognews.DAO.UsersDAO;
import com.blognews.model.Article;
import com.blognews.model.Categories;
import com.blognews.model.Users;

@WebServlet(urlPatterns = { "/admin", "/admin/login", "/admin/delete", "/admin/edit", "/upload/*", "/exit",
		"/admin/category/add", "/admin/category/del", "/admin/category/upd", "/admin/delete/article" })
@MultipartConfig(
	    fileSizeThreshold = 1024 * 1024,
	    maxFileSize = 1024 * 1024 * 10,     // 10MB
	    maxRequestSize = 1024 * 1024 * 20   // 20MB
	)
public class Admincontroller extends HttpServlet {
	private static final long serialVersionUID = -7925968264603100067L;
	private static final String UPLOAD_DIR = "D:/java/image/users";
	private static final String UPLOAD_DIR1 = "D:/java/image/article";

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		String action = request.getParameter("action"); // tao action

		if (request.getServletPath().equals("/admin")) {
			getall(request, response);
			return;
		}
		if (request.getServletPath().equals("/admin/login")) {
			RequestDispatcher rs = request.getRequestDispatcher("/views/admin/login.jsp");
			rs.forward(request, response);
			return;
		}
		if (request.getServletPath().equals("/exit")) {
			exit(request, response);
			return;
		}

		display(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		String action = request.getParameter("action");
		if (request.getServletPath().equals("/admin/login")) {
			login(request, response);
			return;
		} else if (request.getServletPath().equals("/admin/delete") && action.equals(action)) {
			deluser(request, response);
			return;
		} else if (request.getServletPath().equals("/admin/edit")) {
			updateus(request, response);
			return;
		} else if (request.getServletPath().equals("/admin/category/add")) {
			addcategoris(request, response);
			return;
		} else if (request.getServletPath().equals("/admin/category/del")) {
			delcategory(request, response);
			return;
		} else if (request.getServletPath().equals("/admin/category/upd")) {
			updatecategoris(request, response);
			return;
		} else if (request.getServletPath().equals("/admin/delete/article")) {
			delarticle(request, response);
			return;
		}

	}

	protected void doDelete(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

	}

	// LẤY DATA CHO ADMIN--------
	protected void getall(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// LIST DANH MỤC
		CategoriesDAO dao1 = new CategoriesDAO();
		List<Categories> list = dao1.getall();
		request.setAttribute("categoris", list);
		// LIST USER
		UsersDAO dao = new UsersDAO();
		List<Users> ls = dao.getall();
		String a = null;
		request.setAttribute("kq", a);
		request.setAttribute("users", ls);
		// LIST ARTICLE
		ArticleDAO dao2 = new ArticleDAO();
		List<Article> list1 = dao2.getAll();
		request.setAttribute("article", list1);

		RequestDispatcher rp = request.getRequestDispatcher("/views/admin/index-admin.jsp");
		rp.forward(request, response);
	}

	// ----------------ĐĂNG XUẤT-------------------
	protected void exit(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.invalidate();
		}
		response.sendRedirect(request.getContextPath() + "/admin");
	}

	// --------------------------------ĐĂNG NHẬP------------------------
	protected void login(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		UsersDAO dao = new UsersDAO();
		request.setCharacterEncoding("UTF-8");
		String email = request.getParameter("email");
		String password = request.getParameter("password");
		if (email == null || password == null) {
			request.setAttribute("kq", "không de pass hoặc username bị trống");
			RequestDispatcher rs = request.getRequestDispatcher("/views/admin/login.jsp");
			rs.forward(request, response);
			return;
		} else {
			Users us = dao.login(email, password);
			if (us == null) {
				request.setAttribute("kq", "tài khaonr mật khẩu bị sai");
				RequestDispatcher rs = request.getRequestDispatcher("/views/admin/login.jsp");
				rs.forward(request, response);
				return;
			} else {
				// ✅ LOGIN THÀNH CÔNG → LƯU SESSION
				HttpSession session = request.getSession();
				session.setAttribute("user", us);

				// redirect để tránh submit lại form
				response.sendRedirect(request.getContextPath() + "/admin");
			}
		}
	}

	// ---------------------------------XÓA TÀI KHOẢN -------------------------
	protected void deluser(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		UsersDAO dao = new UsersDAO();
		request.setCharacterEncoding("UTF-8");
		String id = request.getParameter("id");
		if (id == null || id.isEmpty()) {
			response.getWriter().println("id = null hoặc rỗng");
			return;
		}
		int a = Integer.parseInt(id);
		HttpSession session = request.getSession();
		session.removeAttribute("kq1");
		session.removeAttribute("kq");
		// check admin
		if (dao.inspectadmin(a)) {
			session.setAttribute("kq1", "do not delete account administrator");
			response.sendRedirect(request.getContextPath() + "/admin");
			return;
		}

		if (dao.deleteuser(a)) {
			session.setAttribute("kq", "xoa thanh cong");
			response.sendRedirect(request.getContextPath() + "/admin");
			return;

		} else {
			session.setAttribute("kq1", "xoa khong thanh cong");
			response.sendRedirect(request.getContextPath() + "/admin");
			return;
		}
	}

	// ---------------------------------SỬA TÀI KHOẢN ---------------------------
	protected void updateus(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		UsersDAO dao = new UsersDAO();

		String img = null;
		Part filePart = request.getPart("avatar");
		img = upload(filePart);
		if (img == null) {
			img = request.getParameter("av");
		}
		request.setCharacterEncoding("UTF-8");
		String username = request.getParameter("username");
		String email = request.getParameter("email");
		String a = request.getParameter("id");
		String b = request.getParameter("role_id");
		int id = Integer.parseInt(a);
		int role = Integer.parseInt(b);
		HttpSession session = request.getSession(false);
		session.removeAttribute("kq");
		session.removeAttribute("kq1");
		if (dao.updateuser(id, username, email, img, role)) {
			session.setAttribute("kq", "Sua thanh cong");
			response.sendRedirect(request.getContextPath() + "/admin");
			return;
		}
		session.setAttribute("kq1", "Sua khong thanh cong trùng username hoặc email");
		response.sendRedirect(request.getContextPath() + "/admin");

	}

	// -----THÊM DANH MỤC---------
	protected void addcategoris(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		CategoriesDAO dao = new CategoriesDAO();
		request.setCharacterEncoding("UTF-8");
		String name = request.getParameter("name");
		//String slug = request.getParameter("slug");
		HttpSession session = request.getSession(false);
		session.removeAttribute("kq");
		session.removeAttribute("kq1");
		if (dao.addcategory(name)) {
			session.setAttribute("kq", "thêm thành công danh mục");
			response.sendRedirect(request.getContextPath() + "/admin");
			return;
		} else {
			session.setAttribute("kq1", "tên danh mục bị trùng");
			response.sendRedirect(request.getContextPath() + "/admin");
		}
	}

	// -------XÓA DANH MỤC-------------
	protected void delcategory(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		CategoriesDAO dao = new CategoriesDAO();
		request.setCharacterEncoding("UTF-8");
		String a = request.getParameter("id");
		int id = Integer.parseInt(a);
		HttpSession session = request.getSession(false);
		session.removeAttribute("kq");
		session.removeAttribute("kq1");
		if (dao.delcategory(id)) {
			session.setAttribute("kq", "xóa thành công");
			response.sendRedirect(request.getContextPath() + "/admin");
			return;
		} else {
			session.setAttribute("kq1", "xóa không thành công");
			response.sendRedirect(request.getContextPath() + "/admin");
		}
	}

	// ----------SỬA DANH MỤC--------------
	protected void updatecategoris(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		CategoriesDAO dao = new CategoriesDAO();
		String name = request.getParameter("name");
		// String slug = request.getParameter("slug");
		String a = request.getParameter("id");
		int id = Integer.parseInt(a);
		HttpSession session = request.getSession(false);
		session.removeAttribute("kq");
		session.removeAttribute("kq1");
		if (dao.updatecategory(name, id)) {
			session.setAttribute("kq", "sửa thành công");
			response.sendRedirect(request.getContextPath() + "/admin");
			return;
		} else {
			session.setAttribute("kq1", "Trùng tên với danh mục khác");
			response.sendRedirect(request.getContextPath() + "/admin");
			return;
		}
	}

	// --------------XÓA BÀI VIẾT ---------------
	protected void delarticle(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		ArticleDAO dao = new ArticleDAO();
		String a = request.getParameter("id");
		int id = Integer.parseInt(a);
		HttpSession session = request.getSession();
		session.removeAttribute("kq");
		session.removeAttribute("kq1");
		if (dao.delarticle(id)) {
			session.setAttribute("kq", "xóa thành công");
			response.sendRedirect(request.getContextPath() + "/admin");
			return;
		} else {
			session.setAttribute("kq1", "xóa không thành công");
			response.sendRedirect(request.getContextPath() + "/admin");
		}
	}

//***********************************************************************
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

//************************************************************************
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
		File dir = new File(UPLOAD_DIR);
		File dir1 = new File(UPLOAD_DIR1);

		// Tìm file trong thư mục 1
		File file = new File(dir, fileName);
		if (!file.exists() || file.isDirectory()) {
			// Nếu không có trong thư mục 1 thì kiểm tra thư mục 2
			file = new File(dir1, fileName);
			if (!file.exists() || file.isDirectory()) {
				response.sendError(HttpServletResponse.SC_NOT_FOUND);
				return;
			}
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

}
