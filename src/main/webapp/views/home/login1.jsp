<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ include file="/commons/tablib.jsp"%>
<html lang="vi">
<head>
<meta charset="UTF-8">
<title>Đăng nhập blog</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/views/style/css/home/register.css">

</head>

<body>

	<div class="container">

		<h2>Đăng Nhập</h2>

		<!-- THÔNG BÁO -->

		<c:if test="${not empty kq}">
			<div class="toast toast-success">${kq}</div>
		</c:if>

		<c:if test="${not empty kq1}">
			<div class="toast toast-error">${kq1}</div>
		</c:if>


		<form action="login" method="post" enctype="multipart/form-data">

			<label>Email</label> <input type="email" name="email" required>

			<label>Password</label> <input type="password" name="password"
				required>

			<button type="submit">Đăng nhập</button>

		</form>


		<div class="social-login">

			<p>Hoặc đăng nhập bằng</p>

			<a class="social-btn google" href="${pageContext.request.contextPath}/login-google">
				Đăng nhập Google </a> <a class="social-btn facebook"
				href="${pageContext.request.contextPath}/login-facebook"> Đăng
				nhập Facebook </a>
				
				

		</div>
		<div class="login-link">

			Chưa có tài khoản? <a
				href="${pageContext.request.contextPath}/register"> Đăng Ký </a> | <a
				href="${pageContext.request.contextPath}/forgot-password">Quên mật khẩu</a>

		</div>
	</div>


</body>
</html>