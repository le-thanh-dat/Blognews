<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/tablib.jsp"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Tìm kiếm</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/views/style/css/home/seach.css">
</head>
<body>
	<div class="search-box">
		<form action="${pageContext.request.contextPath}/search" method="get">
			<input name="keyword" placeholder="Tìm kiếm...">
			<button>Tìm</button>
		</form>
	</div>


	<c:forEach var="a" items="${article}">
		<a href="${pageContext.request.contextPath}/article?id=${a.id}"
			class="article-link article-item">

			<div class="article-card">
				<img loading="lazy"
					src="${pageContext.request.contextPath}/upload/${a.thumbnail}">

				<div class="article-info">
					<h4 class="article-title">${a.title}</h4>

					<p class="article-desc">${a.content}</p>

					<span class="article-meta"> ${a.created_at} </span>
				</div>
			</div>

		</a>
	</c:forEach>

</body>