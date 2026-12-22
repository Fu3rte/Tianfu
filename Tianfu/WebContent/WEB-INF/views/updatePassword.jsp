<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	%>
<%
	String ctx = request.getContextPath();
	String error = (String) request.getAttribute("error");
	String errorField = (String) request.getAttribute("errorField");
	String formOldPassword = (String) request.getAttribute("formOldPassword");
	String formNewPassword = (String) request.getAttribute("formNewPassword");
	String formConfirmPassword = (String) request.getAttribute("formConfirmPassword");
	if (formOldPassword == null) formOldPassword = "";
	if (formNewPassword == null) formNewPassword = "";
	if (formConfirmPassword == null) formConfirmPassword = "";
	String msg = (String) request.getAttribute("msg");
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>修改密码 - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
<script src="<%=ctx%>/js/check.js?v=5"></script>
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card">
	<h1>修改密码</h1>
	<p class="hint">新密码至少8个字符，至少2个字母、2个数字，并同时包含大小写字母。</p>

	<% if (error != null && errorField == null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>
	<% if (msg != null) { %>
	<div class="msg ok"><%=(msg)%></div>
	<% } %>

	<form action="<%=ctx%>/updatePassword" method="post" onsubmit="return checkUpdatePassword()">
		<div class="row">
			<label for="oldPassword">原密码</label>
			<input type="password" id="oldPassword" name="oldPassword" value="<%=formOldPassword%>" maxlength="50"
				onblur="checkUpdatePasswordField('oldPassword')">
			<span class="tip" id="tipOld"><%= "oldPassword".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="newPassword">新密码</label>
			<input type="password" id="newPassword" name="newPassword" value="<%=formNewPassword%>" maxlength="50"
				onblur="checkUpdatePasswordField('newPassword')">
			<span class="tip" id="tipNew"><%= "newPassword".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="confirmPassword">确认密码</label>
			<input type="password" id="confirmPassword" name="confirmPassword" value="<%=formConfirmPassword%>" maxlength="50"
				onblur="checkUpdatePasswordField('confirmPassword')">
			<span class="tip" id="tipConfirm"><%= "confirmPassword".equals(errorField) ? (error) : "" %></span>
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
