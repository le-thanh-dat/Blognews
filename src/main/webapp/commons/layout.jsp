<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title><%= request.getAttribute("title") != null ? request.getAttribute("title") : "Blognews" %></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/views/style/css/common/common.css">
</head>
<body>

    <%@ include file="/commons/header.jsp" %>

    <!-- ===== BODY ===== -->
    <main class="main-content">
        <jsp:include page="${contentPage}" />
    </main>

    <%@ include file="/commons/footer.jsp" %>

</body>
</html>
