<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Đăng nhập quản trị</title>
   <link rel="stylesheet"
      href="${pageContext.request.contextPath}/views/style/css/admin/login.css">
      
</head>

<body>

<div class="login-container">
    <form action="login" method="post" class="login-box">

        <h2 class="title">Đăng nhập Admin</h2>

        <!-- Hiển thị lỗi -->
        <c:if test="${not empty kq}">
            <div class="error-msg">${kq}</div>
        </c:if>

        <div class="input-group">
            <label>Email</label>
            <input type="text" name="email" required>
        </div>

        <div class="input-group">
            <label>Mật khẩu</label>
            <input type="password" name="password" required>
        </div>

        <button type="submit" class="btn-login">Đăng nhập</button>

    </form>
</div>

</body>
</html>