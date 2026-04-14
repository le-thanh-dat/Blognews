<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ include file="/commons/tablib.jsp"%>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/views/style/css/common/common.css">

<!-- THÔNG BÁO NỔI -->
<div id="toast-success" class="toast toast-success">
	<span>${kq}</span>
</div>

<div id="toast-error" class="toast toast-error">
	<span>${kq1}</span>
</div>

<header class="header">

	<div class="logo">LOGO</div>

	<div class="time-weather">
		<span
			style="display: flex; align-items: center; gap: 15px; font-size: 13px;">
			<p id="time" style="margin: 0;"></p>
			<p style="margin: 0;">
				Nhiệt độ: <b>${weather.temp}°C</b>
			</p> <img src="https://openweathermap.org/img/wn/${weather.icon}@2x.png"
			style="width: 35px; height: 35px;">
			<p style="margin: 0;">${weather.des}</p>
		</span>
	</div>
	
	<div class="search-box">
		<form action="${pageContext.request.contextPath}/search" method="get">
			<input name="keyword" placeholder="Tìm kiếm...">
			<button>Tìm</button>
		</form>
	</div>


	<div class="login user-menu">
		<c:choose>

			<%-- CHƯA đăng nhập --%>
			<c:when test="${empty sessionScope.user}">
				<a href="${pageContext.request.contextPath}/login">Đăng nhập </a>
				<a href="${pageContext.request.contextPath}/register">/ Đăng ký</a>
			</c:when>

			<%-- ĐÃ đăng nhập --%>
			<c:otherwise>
				<div class="user-box">
					<img class="avatar"
						src="${pageContext.request.contextPath}/upload/${sessionScope.user.avatar}"
						alt="Avatar"> <span class="user-name">
						${sessionScope.user.username} </span>
					<ul class="dropdown">
						<li><a href="${pageContext.request.contextPath}/my-posts">
								📄 Bài viết của tôi </a></li>
						<li><a href="${pageContext.request.contextPath}/addarticle">
								✍️ Tạo bài viết </a></li>
						<li class="divider"></li>
						<li><a href="${pageContext.request.contextPath}/logout">
								🚪 Đăng xuất </a></li>
					</ul>
				</div>
			</c:otherwise>

		</c:choose>

	</div>

</header>
<nav class="main-menu">
	<ul class="menu-list">
		<li><a href="${pageContext.request.contextPath}/home">Trang
				chủ</a></li>
		<c:forEach items="${category}" var="c">
			<li class="menu-item"><a
				href="${pageContext.request.contextPath}/category/${c.slug}">
					${c.name} </a></li>
		</c:forEach>
	</ul>
</nav>

<script>
    function updateTime() {
        const now = new Date();
        document.getElementById("time").innerText =
            now.toLocaleDateString() + " " + now.toLocaleTimeString();
    }
    setInterval(updateTime, 1000);
    updateTime();
    
    /* ================= THÔNG BÁO ================= */
    window.onload = function() {

    	const success = document.getElementById("toast-success");
    	const error = document.getElementById("toast-error");

    	if (success && success.innerText.trim() !== "") {
    		showToast(success);
    	}

    	if (error && error.innerText.trim() !== "") {
    		showToast(error);
    	}
    };

    function showToast(el) {
    	el.classList.add("show");

    	setTimeout(() => {
    		el.classList.remove("show");
    	}, 3000); // 3 giây tự tắt
    }

</script>
