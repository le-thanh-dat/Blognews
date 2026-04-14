<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Đổi mật khẩu</title>

<style>
body {
    font-family: Arial, sans-serif;
    background: #f5f5f5;
    margin: 0;
}

/* Căn giữa đẹp hơn */
.container {
    width: 360px;
    margin: 120px auto;
    background: #fff;
    padding: 25px 30px;
    border-radius: 8px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

/* Tiêu đề */
h2 {
    text-align: center;
    margin-bottom: 20px;
    color: #333;
}

/* Input gọn hơn */
input {
    width: 100%;
    padding: 10px;
    margin-top: 8px;
    border: 1px solid #ccc;
    border-radius: 5px;
    outline: none;
    box-sizing: border-box;
}

/* Focus cho dễ nhìn */
input:focus {
    border-color: green;
}

/* Button cân hơn */
button {
    width: 100%;
    padding: 11px;
    background: green;
    color: white;
    border: none;
    margin-top: 18px;
    border-radius: 5px;
    cursor: pointer;
    font-size: 15px;
}

/* Hover mượt hơn */
button:hover {
    background: #0a8f0a;
}

/* Message */
.msg {
    text-align: center;
    margin-top: 12px;
    color: red;
    font-size: 14px;
}
</style>
</head>

<body>

<div class="container">
    <h2>Đổi mật khẩu</h2>
    <form action="reset-password" method="post">
        <input type="hidden" name="token" value="${token}">

        <label>Mật khẩu mới:</label>
        <input type="password" name="password" required>

        <label>Nhập lại mật khẩu:</label>
        <input type="password" name="confirm" required>

        <button type="submit">Đổi mật khẩu</button>
    </form>

    <div class="msg">
        ${error}
    </div>
</div>

</body>
</html>