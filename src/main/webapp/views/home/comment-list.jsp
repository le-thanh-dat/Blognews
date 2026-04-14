<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ include file="/commons/tablib.jsp"%>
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
					<button class="like-btn" data-id="${c.id}" data-liked="${c.liked}">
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
						action="${pageContext.request.contextPath}/comment" method="post">
						<input type="hidden" name="articleId" value="${articleid.id}">
						<input type="hidden" name="parentId" value="${c.id}">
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
								<input type="hidden" name="articleId" value="${articleid.id}">
								<input type="hidden" name="parentId" value="${c.id}">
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