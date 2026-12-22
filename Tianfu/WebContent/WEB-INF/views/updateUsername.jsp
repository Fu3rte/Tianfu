<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="bean.User"%>
<%
	String ctx = request.getContextPath();
	User me = (User) session.getAttribute("user");
	String newUsername = (String) request.getAttribute("newUsername");
	if (newUsername == null) {
		newUsername = "";
	}
	String error = (String) request.getAttribute("error");
	String errorField = (String) request.getAttribute("errorField");
	String msg = (String) request.getAttribute("msg");
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>修改用户名 - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
<script src="<%=ctx%>/js/check.js?v=5"></script>
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card">
	<h1>修改用户名</h1>
	<p class="hint">当前用户名：<%=(me.getUsername())%></p>

	<% if (error != null && errorField == null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>
	<% if (msg != null) { %>
	<div class="msg ok"><%=(msg)%></div>
	<% } %>

	<form action="<%=ctx%>/updateUsername" method="post" onsubmit="return checkUpdateUsername()">
		<input type="hidden" id="usernameExclude" value="<%=me.getEmployeeId()%>">
		<input type="hidden" id="currentUsername" value="<%=me.getUsername()%>">
		<div class="row">
			<label for="username">新用户名</label>
			<input type="text" id="username" name="username" value="<%=(newUsername)%>"
				maxlength="30" onblur="checkUsernameExists()">
			<span class="tip" id="tipUsername"><%= "username".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row actions">
			<button type="submit">提 交</button>
			<a class="link" href="<%=ctx%>/profile">返回个人资料</a>
		</div>
	</form>
</div>

<%@ include file="footer.jsp"%>

</body>
</html>
