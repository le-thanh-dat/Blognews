<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ include file="/commons/tablib.jsp"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>${articleid.title}</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/views/style/css/home/detail.css">
</head>
<body>

	<%@ include file="/commons/header.jsp"%>

	<!-- ===== BODY ===== -->
	<main class="main-content">
		<div class="container">

			<div class="left">
				<!-- ===== CHI TIẾT BÀI VIẾT ===== -->
				<div class="article-detail">

					<h1 id="title"></h1>
					<br>

					<div id="view-body"></div>
					<br>
					<p>Tác giả : ${articleid.authorName}</p>
				</div>
				<!-- ===== COMMENT ===== -->
				<section class="box bottom-left">
					<c:choose>
						<%-- User đã đăng nhập --%>
						<c:when test="${not empty sessionScope.user}">
							<form action="${pageContext.request.contextPath}/comment"
								method="post" class="comment-form">

								<!-- article id -->
								<input type="hidden" name="articleId" value="${articleid.id}" />

								<!-- comment content -->
								<textarea name="content" placeholder="Nhập bình luận..."
									required rows="3"></textarea>

								<button type="submit">Gửi bình luận</button>
							</form>
						</c:when>

						<%-- User chưa đăng nhập --%>
						<c:otherwise>
							<p style="color: #777">
								Bạn cần <a href="${pageContext.request.contextPath}/login">đăng
									nhập</a> để bình luận.
							</p>
						</c:otherwise>
					</c:choose>
					<!-- ===== DANH SÁCH COMMENT ===== -->
					<div class="comment-list" id="comment-list">

						<c:forEach var="c" items="${comments}">
							<!-- comment cha -->
							<c:if test="${c.parent_id == null}">
								<div class="comment-item">

									<div class="comment-avatar">
										<img
											src="${pageContext.request.contextPath}/upload/${c.users.avatar}">
									</div>

									<div class="comment-content">
										<b>${c.users.username}</b> <span class="time">${c.created_at}</span>

										<p>${c.content}</p>

										<div class="comment-action">
											<button class="like-btn" data-id="${c.id}"
												data-liked="${c.liked}">
												👍 <span class="like-count">${c.likeCount}</span>
											</button>
											<c:set var="hasReply" value="false" />

											<c:forEach var="x" items="${comments}">
												<c:if test="${x.parent_id == c.id}">
													<c:set var="hasReply" value="true" />
												</c:if>
											</c:forEach>

											<c:if test="${hasReply}">
												<button class="toggle-reply-btn">Xem Thêm</button>
											</c:if>

											<c:if test="${not empty sessionScope.user}">
												<button class="reply-btn">Trả lời</button>
											</c:if>

											<form class="reply-form" style="display: none"
												action="${pageContext.request.contextPath}/comment"
												method="post">
												<input type="hidden" name="articleId"
													value="${articleid.id}"> <input type="hidden"
													name="parentId" value="${c.id}">
												<textarea name="content" rows="2"></textarea>
												<button type="submit">Gửi</button>
											</form>

										</div>
									</div>
								</div>

								<!-- comment con -->
								<div class="comment-reply" style="display: none;">
									<c:forEach var="r" items="${comments}">
										<c:if test="${r.parent_id == c.id}">
											<div class="comment-item reply">

												<div class="comment-avatar">
													<img
														src="${pageContext.request.contextPath}/upload/${r.users.avatar}">
												</div>

												<div class="comment-content">
													<b>${r.users.username}</b> <span class="time">${r.created_at}</span>
													<p>
														<b>@</b><b>${c.users.username}</b> ${r.content}
													</p>
													<button class="like-btn" data-id="${r.id}"
														data-liked="${r.liked}">
														👍 <span class="like-count">${r.likeCount}</span>
													</button>
													<c:if test="${not empty sessionScope.user}">
														<button class="reply-btn" data-user="${r.users.username}">
															Trả lời</button>
													</c:if>
													<form class="reply-form" style="display: none"
														action="${pageContext.request.contextPath}/comment"
														method="post">
														<input type="hidden" name="articleId"
															value="${articleid.id}"> <input type="hidden"
															name="parentId" value="${c.id}">
														<textarea name="content" rows="2"></textarea>
														<button type="submit">Gửi</button>
													</form>
												</div>
											</div>
										</c:if>
									</c:forEach>
								</div>

							</c:if>
						</c:forEach>
						<!-- ===== NÚT XEM THÊM ===== -->
						
					</div>

				</section>
			</div>

			<!-- =====  BÀI VIẾT MỚI NHẤT ===== -->
			<aside class="right">
				<section class="comment-box"></section>
				<h4>bài viết mới nhất</h4>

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

	<script>
	const blocks = ${articleid.block};
    const url = "${pageContext.request.contextPath}/upload/";
    const title = "${articleid.title}";

    document.addEventListener("DOMContentLoaded", function () {

        document.getElementById("title").textContent = title;

        let html = "";

        blocks.sort((a, b) => a.sort_oder - b.sort_oder);

        blocks.forEach(b => {

            if (b.type === "text" && b.value) {
                html += "<p>" + b.value + "</p><br>";
            }

            if (b.type === "image" && b.src) {
                html += '<img src="' + url + b.src + '" style="max-width:100%;margin:10px 0"><br>';

                if (b.desc) {
                    html += '<small style="color:#666">' + b.desc + '</small>';
                }

                html += '<hr><br>';
            }
        });

        document.getElementById("view-body").innerHTML = html;
    });
</script>

	<script>
document.querySelectorAll(".like-btn").forEach(btn => {
    btn.addEventListener("click", function () {

        const commentId = this.dataset.id;

        fetch("${pageContext.request.contextPath}/comment-like", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: "commentId=" + commentId
        })
        .then(res => res.json())
        .then(data => {
            if (data.success) {
                this.querySelector(".like-count").textContent = data.likeCount;
            }
            else {
                alert("Bạn cần đăng nhập");
            }
        });
    });
});
</script>
	<script>
document.querySelectorAll(".reply-btn").forEach(btn => {
    btn.addEventListener("click", function () {

        // đóng tất cả form khác
        document.querySelectorAll(".reply-form").forEach(f => {
            if (f !== this.nextElementSibling) {
                f.style.display = "none";
            }
        });

        const form = this.nextElementSibling;
        const textarea = form.querySelector("textarea");

        // toggle form hiện tại
        form.style.display = form.style.display === "block" ? "none" : "block";

        // reply comment con thì thêm @username
        if (this.dataset.user) {
            textarea.value = "@" + this.dataset.user + " ";
        } else {
            textarea.value = "";
        }

        textarea.focus();
    });
});
</script>
	<script>
document.querySelectorAll(".toggle-reply-btn").forEach(btn => {
    btn.addEventListener("click", function () {

        const commentItem = this.closest(".comment-item");
        const replyBox = commentItem.nextElementSibling;

        if (!replyBox || !replyBox.classList.contains("comment-reply")) return;

        if (replyBox.style.display === "block") {
            replyBox.style.display = "none";
            this.textContent = "Xem Thêm";
        } else {
            replyBox.style.display = "block";
            this.textContent = "Ẩn xuống";
        }
    });
});
</script>
<script>
document.addEventListener("DOMContentLoaded", function () {

    const btn = document.getElementById("load-more-btn");
    const list = document.getElementById("comment-list");

    if (!btn || !list) {
        console.error("❌ Thiếu #load-more-btn hoặc #comment-list");
        return;
    }

    btn.addEventListener("click", function () {

        const offsetInput = document.getElementById("offset");
        const offset = offsetInput.value;
        const articleId = ${articleid.id};

        fetch("${pageContext.request.contextPath}/load-comments?articleId="
            + articleId + "&offset=" + offset)
            .then(res => res.text())
            .then(html => {

                if (html.trim() === "") {
                    alert("Không còn bình luận nào");
                    return;
                }

                list.insertAdjacentHTML("beforeend", html);
                offsetInput.value = parseInt(offset) + 10;
            });
    });
});
</script>







</body>
</html>