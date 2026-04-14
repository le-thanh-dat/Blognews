<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/commons/tablib.jsp"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Trang chủ</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/views/style/css/home/index.css">
</head>
<body>

	<%@ include file="/commons/header.jsp"%>

	<main class="main-content">
		<div class="container">

			<!-- CỘT TRÁI -->
			<div class="left">
				<!-- danh sách bài viết theo danh mục -->
				<section class="box top-left">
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

					<button id="loadMore" class="load-more">Xem thêm</button>

				</section>

				<!-- các bài viết đề xuất -->
				<section class="box bottom-left">
					<h3 class="sidebar-title">Các bài viết quan tâm nhất</h3>
					<c:forEach var="c" items="${topviews}">
						<a href="${pageContext.request.contextPath}/article?id=${c.id}"
							class="article-link">

							<div class="article-card">
								<img loading="lazy"
									src="${pageContext.request.contextPath}/upload/${c.thumbnail}">

								<div class="article-info">
									<h4 class="article-title">${c.title}</h4>

									<p class="article-desc">${c.content}</p>

									<span class="article-meta"> ${c.created_at} </span>
								</div>
							</div>

						</a>
					</c:forEach>

				</section>
			</div>

			<!-- CỘT PHẢI -->
			<aside class="right">
				<h3 class="sidebar-title">Các bài viết mới nhất</h3>

				<div class="latest-list">
					<c:forEach var="b" items="${latestnews}">
						<a href="${pageContext.request.contextPath}/article?id=${b.id}"
							class="latest-item"> <img
							src="${pageContext.request.contextPath}/upload/${b.thumbnail}"
							class="latest-thumb">

							<div class="latest-info">
								<h4 class="latest-title">${b.title}</h4>
								<span class="latest-date">${b.created_at}</span>
							</div>

						</a>
					</c:forEach>
				</div>

			</aside>

		</div>
	</main>

	<%@ include file="/commons/footer.jsp"%>
	<script
		src="${pageContext.request.contextPath}/views/style/js/index.js"></script>
</body>
</html>
