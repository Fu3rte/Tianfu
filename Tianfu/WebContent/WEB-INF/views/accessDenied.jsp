<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	%>
<%
	String ctx = request.getContextPath();
	String error = (String) request.getAttribute("error");
	if (error == null) {
		error = "没有访问该页面的权限";
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>无权限 - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card">
	<h1>无权限</h1>
	<div class="msg error"><%=(error)%></div>
	<div class="menu">
		<a href="<%=ctx%>/home">返回首页</a>
	</div>
</div>

<%@ include file="footer.jsp"%>

</body>
</html>
