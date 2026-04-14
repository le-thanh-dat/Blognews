<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ include file="/commons/tablib.jsp"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Admin Dashboard</title>
</head>
<script>
	const contextPath = "${pageContext.request.contextPath}";
</script>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/views/style/css/admin/admin.css">

<body>

	<div class="admin-container">

		<!-- SIDEBAR -->
		<div class="sidebar">
			<h3 class="sidebar-title">Admin Dashboard</h3>
			<ul class="menu">
				<li><a href="#">Quản lý bài viết</a></li>
				<li><a href="#">Quản lý danh mục</a></li>
				<li><a href="#">Quản lý tài khoản</a></li>
				<li><a href="#">Đăng xuất</a></li>
			</ul>
		</div>

		<!-- MAIN CONTENT -->
		<div class="content">
			<div class="content-header">
				<h2>Tên chức năng</h2>
			</div>

			<div class="content-body">
				<p>Vui lòng chọn chức năng bên trái.</p>
			</div>

		</div>

	</div>
	<!-- THÔNG BÁO NỔI -->
	<div id="toast-success" class="toast toast-success">
		<span>${kq}</span>
	</div>

	<div id="toast-error" class="toast toast-error">
		<span>${kq1}</span>
	</div>

	<!-- ================= TEMPLATE ẨN ================= -->

	<!-- TEMPLATE QUẢN LÝ BÀI VIẾT -->
	<div id="article-manager-template" style="display: none">

		<h3>Danh sách bài viết</h3>
		<table border="1" width="100%" cellpadding="8">
			<thead>
				<tr>
					<th>STT</th>
					<th>Tiêu đề</th>
					<th>Tác giả</th>
					<th>Danh mục</th>
					<th>Ngày tạo</th>
					<th>Thao tác</th>
				</tr>
			</thead>

			<tbody>
				<c:forEach var="a" items="${article}" varStatus="st">
					<tr>
						<td style="text-align: center">${st.index + 1}</td>

						<!-- Tiêu đề -->
						<td>${a.title}</td>

						<!-- Tác giả -->
						<td>${a.authorName}</td>

						<!-- Danh mục -->
						<td><c:forEach var="c" items="${a.categories}">
								<span class="badge">${c}</span>
								<br>
							</c:forEach></td>

						<!-- Ngày tạo -->
						<td>${a.created_at}</td>

						<!-- Thao tác -->
						<td style="text-align: center">
							<form action="admin/delete/article" method="post"
								style="display: inline;">
								<input type="hidden" name="action" value="delete"> <input
									type="hidden" name="id" value="${a.id}">
								<button type="submit"
									onclick="return confirm('Xóa bài viết này?')">XÓA</button>
							</form>
							<button class="btn-display" data-title="${a.title}"
								data-thumnail="${a.thumbnail}"
								data-url="${pageContext.request.contextPath}/upload/"
								data-block='<c:out value="${a.block}" />'>XEM</button>
						</td>
					</tr>
				</c:forEach>
			</tbody>
		</table>
	</div>




	<!-- TEMPLATE QUẢN LÝ TÀI KHOẢN -->
	<div id="user-manager-template" style="display: none">
		<h3>Danh sách tài khoản</h3>
		<table border="1" width="100%" cellpadding="8">
			<thead>
				<tr>
					<th>STT</th>
					<th>Username</th>
					<th>Email</th>
					<th>Roles</th>
					<th>Avatar</th>
					<th>Thao tác</th>
				</tr>
			</thead>
			<tbody>
				<c:forEach var="u" items="${users}" varStatus="st">
					<tr style="text-align: center;">
						<td>${st.index + 1}</td>
						<td>${u.username}</td>
						<td>${u.email}</td>
						<td>${u.getrole_id}</td>
						<td><img alt=""
							src="${pageContext.request.contextPath}/upload/${u.avatar}"
							style="width: 50px; height: 50px"></td>
						<td><form action="admin/delete" method="post"
								style="display: inline;">
								<input type="hidden" name="action" value="delete"> <input
									type="hidden" name="id" value="${u.id}">
								<button type="submit"
									onclick="return confirm('Xóa người dùng này?')">XÓA</button>
							</form>
							<button class="btn-update" data-id="${u.id}"
								data-username="${u.username}" data-email="${u.email}"
								data-role="${u.role_id}" data-avatar="${u.avatar}"
								data-url="${pageContext.request.contextPath}/upload/">SUA</button>
					</tr>
				</c:forEach>
			</tbody>
		</table>
	</div>

	<div id="editModal" class="modal" style="display: none;">
		<div class="modal-content">
			<h3>Sửa người dùng</h3>

			<form action="admin/edit" method="post" enctype="multipart/form-data">
				<input type="hidden" name="id" id="edit-id"> <label>Username</label>
				<input type="text" id="edit-username" name="username"> <label>Email</label>
				<input type="email" name="email" id="edit-email"> <label>Role</label>
				<select name="role_id" id="edit-role">
					<option value="1">Admin</option>
					<option value="2">User</option>
				</select> <label>Avatar</label> <img id="edit-avatar" name="av" alt="Avatar"
					width="150" height="200"> <input type="hidden" name="av"
					id="edit-av"> <br> <br> <input type="file"
					id="myFile" name="avatar">
				<button type="submit">Cập nhật</button>
				<button type="button" id="closeModal">Hủy</button>
			</form>
		</div>
	</div>


	<!-- TEMPLATE QUẢN LÝ DANH MỤC -->
	<div id="categoris-manager-template" style="display: none">
		<h3>Danh sách danh mục</h3>
		<button class="btn-post">Thêm danh mục</button>
		<table border="1" width="100%" cellpadding="8">
			<thead>
				<tr>
					<th>STT</th>
					<th>Tên danh mục</th>
					<th>Slug</th>
					<th>Thao tác</th>
				</tr>
			</thead>
			<tbody>
				<c:forEach var="cs" items="${categoris}" varStatus="st">
					<tr style="text-align: center;">
						<td>${st.index + 1}</td>
						<td>${cs.name}</td>
						<td>${cs.slug}</td>
						<td><form action="admin/category/del" method="post"
								style="display: inline;">
								<input type="hidden" name="id" value="${cs.id}">
								<button type="submit"
									onclick="return confirm('Xóa người dùng này?')">XÓA</button>
							</form>
							<button class="btn-upd" data-id="${cs.id}" data-name="${cs.name}">SUA</button>
					</tr>
				</c:forEach>
			</tbody>

		</table>
	</div>
	<!-- model thêm danh mục -->
	<div id="editModal1" class="modal" style="display: none;">
		<div class="modal-content">
			<h3>Thêm danh mục</h3>

			<form action="admin/category/add" method="post"
				enctype="multipart/form-data">
				<label>Tên danh mục</label> <input type="text" name="name">
				<br>
				<button type="submit">Thêm</button>
				<button type="button" id="closeModal">Hủy</button>
			</form>
		</div>
	</div>

	<!-- model sửa danh mục -->
	<div id="editModal2" class="modal" style="display: none;">
		<div class="modal-content">
			<h3>Sửa danh mục</h3>

			<form action="admin/category/upd" method="post"
				enctype="multipart/form-data">
				<input type="hidden" id="edit1-id" name="id"> <label>Tên
					danh mục</label> <input type="text" id="edit1-name" name="name"> 
					
				<br>
				<button type="submit">Sửa</button>
				<button type="button" id="closeModal">Hủy</button>
			</form>
		</div>
	</div>


	<!-- modal xem bài viết -->
	<div id="viewModal" class="modal modal-view" style="display: none;">
		<div class="modal-content modal-view-content">

			<h3 id="title"></h3>

			<!-- nội dung block hiển thị ở đây -->
			<div id="view-body" class="view-body"></div>

			<div class="view-footer">
				<button type="button" id="closeModal">Đóng</button>
			</div>

		</div>
	</div>



	<script
		src="${pageContext.request.contextPath}/views/style/js/admin.js"></script>
</body>
</html>
