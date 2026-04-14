<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ include file="/commons/tablib.jsp"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Đăng ký</title>
<link rel="stylesheet"
href="${pageContext.request.contextPath}/views/style/css/home/register.css">
</head>
<body>

	<div class="container">

		<h2>Đăng ký</h2>

		<!-- THÔNG BÁO -->

		<c:if test="${not empty kq}">
			<div class="toast toast-success">${kq}</div>
		</c:if>

		<c:if test="${not empty kq1}">
			<div class="toast toast-error">${kq1}</div>
		</c:if>


		<form action="${pageContext.request.contextPath}/register"
			method="post" enctype="multipart/form-data">

			<label>Username</label> <input type="text" name="username" required>

			<label>Email</label> <input type="email" name="email" required>

			<label>Password</label> <input type="password" name="password"
				required>

			<button type="submit">Đăng ký</button>

		</form>

		<div class="login-link">

			Đã có tài khoản? <a href="${pageContext.request.contextPath}/login">
				Đăng Nhập </a>

		</div>
	</div>
	


</body>
</html>