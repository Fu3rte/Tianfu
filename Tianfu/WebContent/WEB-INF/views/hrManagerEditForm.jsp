<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="bean.Employee"%>
<%
	String ctx = request.getContextPath();
	Employee e = (Employee) request.getAttribute("formEmployee");
	String error = (String) request.getAttribute("error");
	String errorField = (String) request.getAttribute("errorField");
	String formNewPassword = (String) request.getAttribute("formNewPassword");
	if (formNewPassword == null) formNewPassword = "";
	if (e == null) {
		e = new Employee();
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>修改HR - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
<script src="<%=ctx%>/js/check.js?v=5"></script>
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card">
	<h1>修改HR</h1>
	<% if (error != null && errorField == null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>

	<form action="<%=ctx%>/hrManagers" method="post" onsubmit="return checkHrManagerForm()">
		<input type="hidden" name="action" value="update">
		<input type="hidden" name="id" value="<%=e.getId()%>">
		<div class="row">
			<label>工号</label>
			<div class="readonly"><%=(e.getEmployeeNo())%></div>
		</div>
		<div class="row">
			<label for="username">登录账号</label>
			<% if (e.hasAccount()) { %>
			<input type="hidden" id="usernameExclude" value="<%=e.getId()%>">
			<input type="text" id="username" name="accountUsername" value="<%=(e.getAccountUsername())%>" maxlength="30"
				onblur="checkUsernameExists()">
			<span class="tip" id="tipUsername"><%= "username".equals(errorField) ? (error) : "" %></span>
			<% } else { %>
			<div class="readonly">未创建账号</div>
			<% } %>
		</div>
		<div class="row">
			<label for="name">姓名</label>
			<input type="text" id="name" name="name" value="<%=(e.getName())%>" maxlength="50"
				onblur="checkNameField('name', 'tipName')">
			<span class="tip" id="tipName"><%= "name".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="phone">手机</label>
			<input type="text" id="phone" name="phone" value="<%=(e.getPhone())%>" maxlength="11"
				onblur="checkPhoneField('phone', 'tipPhone')">
			<span class="tip" id="tipPhone"><%= "phone".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="email">邮箱</label>
			<input type="text" id="email" name="email" value="<%=(e.getEmail())%>" maxlength="50"
				onblur="checkEmailField('email', 'tipEmail')">
			<span class="tip" id="tipEmail"><%= "email".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="newPassword">重置登录密码</label>
			<input type="password" id="newPassword" name="newPassword" value="<%=formNewPassword%>" maxlength="50"
				onblur="checkOptionalPasswordField('newPassword', 'tipNewPassword')">
			<span class="tip" id="tipNewPassword"><%= "newPassword".equals(errorField) ? (error) : "留空表示不修改"%></span>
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
