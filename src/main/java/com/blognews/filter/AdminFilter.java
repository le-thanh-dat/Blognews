package com.blognews.filter;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.blognews.DAO.UsersDAO;
import com.blognews.model.Users;
import com.mysql.cj.jdbc.interceptors.SessionAssociationInterceptor;

@WebFilter(urlPatterns = {"/admin"})
public class AdminFilter implements Filter {

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest req = (HttpServletRequest) request;
		HttpServletResponse res = (HttpServletResponse) response;
		HttpSession session = req.getSession(false);
		String uri = req.getRequestURI();// laays url
		int a = 0;
		
		UsersDAO dao = new UsersDAO();
		if(a == 0) {
			String ac = "D:/datn/exter/Blognews/src/main/webapp/views/style/img/users/user.png";
			uploadFromPath(ac);
			dao.createadmin();//tao admin
			a++;
		}
		
//		// ✅ cho phép truy cập trang login
//        if (uri.endsWith("/admin/login")) {
//            chain.doFilter(req, res);
//            return;
//        }
        
		// Kiểm tra đăng nhập
        if (session == null || session.getAttribute("user") == null) {
            res.sendRedirect(req.getContextPath() + "/admin/login");
            return;
        }
        Users us = (Users) session.getAttribute("user");
        if(us.getRole_id() != 1) {
        	req.getSession().setAttribute("kq", "Không có quyền truy cập");
        	res.sendRedirect(req.getContextPath() + "/admin/login");
        	return;
		}
        chain.doFilter(request, response);
        
        
		
	}

	@Override
	public void destroy() {
		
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
		    String fileName = originalName;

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
}
