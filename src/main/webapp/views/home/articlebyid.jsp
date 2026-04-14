<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ include file="/commons/tablib.jsp"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Bài viết của tôi</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/views/style/css/home/articlebyid.css">
</head>
<body>
	<%@ include file="/commons/header.jsp"%>

	<main class="main-content">
		<div class="container">
			<h1>Bài viết của tôi</h1>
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

								<div class="article-bottom">
									<span class="article-meta">${a.created_at}</span><br>
									<h6>lượt xem :  ${a.views}</h6>
									

									<div class="article-actions">
										<form action="delete" method="post"
											style="display: inline;">
											<input type="hidden" name="action" value="delete"> <input
												type="hidden" name="id" value="${a.id}">
											<button type="submit"
												onclick="return confirm('Xóa bài viết này?')" class="btn-delete">XÓA</button>
										</form>
									</div>
								</div>
							</div>

						</div>

					</a>
				</c:forEach>


			</section>

		</div>
	</main>

	<%@ include file="/commons/footer.jsp"%>

</body>