<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ include file="/commons/tablib.jsp"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Content Editor</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/views/style/css/home/addarticle.css">
</head>
<body>
		
	<%@ include file="/commons/header.jsp" %>
	
	
	
	<div class="layout">

		<!-- CỘT TRÁI -->
		<div class="sidebar">
			<h3>Trình thêm</h3>

			<div class="toolbar">
				<button type="button" onclick="addText()">➕ Text</button>
				<button type="button" onclick="addImage()">🖼️ Image</button>
			</div>

			<hr>

		</div>

		<!-- CỘT PHẢI -->
		<div class="main">

			<div class="header1">Tạo bài viết mới</div>

			<form action="${pageContext.request.contextPath}/article/add"
				method="post" enctype="multipart/form-data" onsubmit="prepareData()">

				<div class="editor" id="editor">

					<label>Tiêu đề bài viết</label><br> <input type="text"
						name="title" class="title-input"
						placeholder="Nhập tiêu đề bài viết"> <br> <br> <label><strong>Danh
							mục :</strong></label>

					<c:forEach var="o" items="${cate}" varStatus="ca">
						<label><input type="checkbox" name="category_id"
							value="${o.id}"> ${o.name}</label>
					</c:forEach>
					<br><br>
				</div>

				<input type="hidden" name="content" id="contentData"> <br>
				<button type="submit" class="btn-save">💾 Tạo bài viết</button>
			</form>

		</div>

	</div>
	
	<%@ include file="/commons/footer.jsp" %>

	<script
		src="${pageContext.request.contextPath}/views/style/js/addarticle.js"></script>
</body>

</html>