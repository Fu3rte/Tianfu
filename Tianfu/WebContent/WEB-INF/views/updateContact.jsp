<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="bean.User"%>
<%
	String ctx = request.getContextPath();
	User me = (User) session.getAttribute("user");
	String error = (String) request.getAttribute("error");
	String errorField = (String) request.getAttribute("errorField");
	String msg = (String) request.getAttribute("msg");
	String formPhone = (String) request.getAttribute("formPhone");
	String formEmail = (String) request.getAttribute("formEmail");
	if (formPhone == null) formPhone = "";
	if (formEmail == null) formEmail = "";
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>修改联系方式 - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
<script src="<%=ctx%>/js/check.js?v=5"></script>
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card">
	<h1>修改联系方式</h1>
	<p class="hint">当前手机号：<%=(me == null ? "" : me.getPhone())%>　当前邮箱：<%=(me == null ? "" : me.getEmail())%></p>

	<% if (error != null && errorField == null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>
	<% if (msg != null) { %>
	<div class="msg ok"><%=(msg)%></div>
	<% } %>

	<form action="<%=ctx%>/updateContact" method="post" onsubmit="return checkContactForm()">
		<div class="row">
			<label for="phone">手机</label>
			<input type="text" id="phone" name="phone" value="<%=(formPhone)%>" maxlength="11"
				onblur="checkPhoneField('phone', 'tipPhone')">
			<span class="tip" id="tipPhone"><%= "phone".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="email">邮箱</label>
			<input type="text" id="email" name="email" value="<%=(formEmail)%>" maxlength="50"
				onblur="checkEmailField('email', 'tipEmail')">
			<span class="tip" id="tipEmail"><%= "email".equals(errorField) ? (error) : "" %></span>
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
