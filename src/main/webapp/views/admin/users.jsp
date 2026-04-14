<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ include file="/commons/tablib.jsp"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
</head>
<body>
	<h1>HELO9OOOOO</h1>
	<c:forEach var="a" items="${user}">
		<div>
			<h2>id : ${a.id}</h2>
			<h2>${a.username}</h2>
			<p>${a.password}</p>
			<p>${a.access}</p>
		</div>
		<hr>
	</c:forEach>

</body>
</html>