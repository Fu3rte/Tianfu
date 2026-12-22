<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="bean.User"%>
<%
	String ctx = request.getContextPath();
	String preUsername = request.getParameter("username");
	if (preUsername == null) {
		preUsername = (String) request.getAttribute("username");
	}
	if (preUsername == null) {
		preUsername = "";
	}
	String prePassword = request.getParameter("password");
	if (prePassword == null) {
		prePassword = (String) request.getAttribute("password");
	}
	if (prePassword == null) {
		prePassword = "";
	}
	String error = (String) request.getAttribute("error");
	String errorField = (String) request.getAttribute("errorField");
	String msg = request.getParameter("msg");
	if (error == null) {
		if ("illegal".equals(msg)) {
			error = "非法访问，请登录！";
		} else if ("disabled".equals(msg)) {
			error = "账号已停用或员工已离职，请联系HR";
		} else if ("error".equals(msg)) {
			error = "系统繁忙，请稍后重试";
		}
	}
	User loginUser = (User) session.getAttribute("user");
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
<script src="<%=ctx%>/js/check.js?v=5"></script>
</head>
<body>

<div class="card">
	<h1>天福企业管理系统</h1>
	<p class="hint">请输入用户名和密码。</p>

	<% if (error != null && errorField == null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>
	<% if (loginUser != null) { %>
	<div class="msg ok">
		当前已登录：<%=(loginUser.getUsername())%>（<%=(loginUser.getName())%>），
		<a class="link" href="<%=ctx%>/home">进入首页</a>
	</div>
	<% } %>

	<form action="<%=ctx%>/login" method="post" onsubmit="return checkLogin()">
		<div class="row">
			<label for="username">用户名</label>
			<input type="text" id="username" name="username" value="<%=(preUsername)%>"
				maxlength="30" autocomplete="username" onblur="checkLoginField('username')">
			<span class="tip" id="tipUsername"><%= "username".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="password">密码</label>
			<input type="password" id="password" name="password" value="<%=(prePassword)%>" maxlength="50"
				autocomplete="current-password" onblur="checkLoginField('password')">
			<span class="tip" id="tipPassword"><%= "password".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row actions">
			<button type="submit">登 录</button>
		</div>
	</form>
</div>

<%@ include file="/WEB-INF/views/footer.jsp"%>

</body>
</html>
