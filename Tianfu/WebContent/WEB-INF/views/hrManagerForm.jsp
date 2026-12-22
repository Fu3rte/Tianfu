<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	%>
<%
	String ctx = request.getContextPath();
	String error = (String) request.getAttribute("error");
	String errorField = (String) request.getAttribute("errorField");
	String formInitialPassword = (String) request.getAttribute("formInitialPassword");
	if (formInitialPassword == null) formInitialPassword = "";
	String name = (String) request.getAttribute("formName");
	String phone = (String) request.getAttribute("formPhone");
	String email = (String) request.getAttribute("formEmail");
	String username = (String) request.getAttribute("formUsername");
	if (name == null) name = "";
	if (phone == null) phone = "";
	if (email == null) email = "";
	if (username == null) username = "";
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>新增HR - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
<script src="<%=ctx%>/js/check.js?v=5"></script>
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card">
	<h1>新增HR</h1>
	<% if (error != null && errorField == null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>

	<form action="<%=ctx%>/hrManagers" method="post" onsubmit="return checkHrManagerForm()">
		<input type="hidden" name="action" value="save">
		<div class="row">
			<label for="name">姓名</label>
			<input type="text" id="name" name="name" value="<%=(name)%>" maxlength="50"
				onblur="checkNameField('name', 'tipName')">
			<span class="tip" id="tipName"><%= "name".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="phone">手机</label>
			<input type="text" id="phone" name="phone" value="<%=(phone)%>" maxlength="11"
				onblur="checkPhoneField('phone', 'tipPhone')">
			<span class="tip" id="tipPhone"><%= "phone".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="email">邮箱</label>
			<input type="text" id="email" name="email" value="<%=(email)%>" maxlength="50"
				onblur="checkEmailField('email', 'tipEmail')">
			<span class="tip" id="tipEmail"><%= "email".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="username">初始用户名</label>
			<input type="text" id="username" name="username" value="<%=(username)%>" maxlength="30"
				onblur="checkUsernameExists()">
			<span class="tip" id="tipUsername"><%= "username".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="initialPassword">初始密码</label>
			<input type="password" id="initialPassword" name="initialPassword" value="<%=formInitialPassword%>" maxlength="50"
				onblur="checkPasswordField('initialPassword', 'tipInitialPassword')">
			<span class="tip" id="tipInitialPassword"><%= "initialPassword".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row actions">
			<button type="submit">保 存</button>
			<a class="link" href="<%=ctx%>/hrManagers">返回列表</a>
		</div>
	</form>
</div>

<%@ include file="footer.jsp"%>

</body>
</html>
