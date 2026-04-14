<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Quên mật khẩu</title>

<style>
body {
    font-family: Arial, sans-serif;
    background: linear-gradient(135deg, #36d1dc, #5b86e5);
    margin: 0;
}

/* Card */
.container {
    width: 360px;
    margin: 120px auto;
    background: #fff;
    padding: 30px;
    border-radius: 12px;
    box-shadow: 0 8px 25px rgba(0, 0, 0, 0.2);
}

/* Title */
h2 {
    text-align: center;
    margin-bottom: 20px;
    color: #333;
}

/* Label */
label {
    display: block;
    margin-bottom: 5px;
    color: #555;
    font-size: 14px;
}

/* Input */
input {
    width: 100%;
    padding: 12px;
    border-radius: 6px;
    border: 1px solid #ccc;
    outline: none;
    box-sizing: border-box;
    margin-bottom: 15px;
    transition: 0.3s;
}

/* Focus */
input:focus {
    border-color: #5b86e5;
    box-shadow: 0 0 5px rgba(91, 134, 229, 0.5);
}

/* Button */
button {
    width: 100%;
    padding: 12px;
    border: none;
    border-radius: 6px;
    background: linear-gradient(135deg, #5b86e5, #36d1dc);
    color: white;
    font-size: 15px;
    cursor: pointer;
    transition: 0.3s;
}

/* Hover */
button:hover {
    opacity: 0.9;
    transform: translateY(-1px);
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
    <h2>Quên mật khẩu</h2>

    <form action="forgot-password" method="post">
        <label>Email</label>
        <input type="email" name="email" placeholder="Nhập email của bạn" required>

        <button type="submit">Gửi link reset</button>
    </form>

    <div class="msg">
        ${error}
        ${success}
    </div>
</div>

</body>
</html>