<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="bean.Supplier"%>
<%
	String ctx = request.getContextPath();
	Supplier s = (Supplier) request.getAttribute("supplier");
	String error = (String) request.getAttribute("error");
	String errorField = (String) request.getAttribute("errorField");
	if (s == null) {
		s = new Supplier();
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title><%=s.getId() > 0 ? "修改供应商" : "新增供应商"%> - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
<script src="<%=ctx%>/js/check.js?v=5"></script>
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card">
	<h1><%=s.getId() > 0 ? "修改供应商" : "新增供应商"%></h1>
	<% if (error != null && errorField == null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>

	<form action="<%=ctx%>/suppliers" method="post" onsubmit="return checkSupplierForm()">
		<input type="hidden" name="action" value="save">
		<input type="hidden" name="id" value="<%=s.getId()%>">
		<div class="row">
			<label for="name">名称</label>
			<input type="text" id="name" name="name" value="<%=s.getName() == null ? "" : s.getName()%>" maxlength="100"
				onblur="checkRequiredField('name', 'tipName', '供应商名称')">
			<span class="tip" id="tipName"><%= "name".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="contact">联系人</label>
			<input type="text" id="contact" name="contact" value="<%=s.getContact() == null ? "" : s.getContact()%>" maxlength="50">
		</div>
		<div class="row">
			<label for="phone">电话</label>
			<input type="text" id="phone" name="phone" value="<%=s.getPhone() == null ? "" : s.getPhone()%>" maxlength="20">
			<span class="tip" id="tipPhone"><%= "phone".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="address">地址</label>
			<input type="text" id="address" name="address" value="<%=s.getAddress() == null ? "" : s.getAddress()%>" maxlength="200">
		</div>
		<div class="row actions">
			<button type="submit">保 存</button>
			<a class="link" href="<%=ctx%>/suppliers">返回列表</a>
		</div>
	</form>
</div>

<%@ include file="footer.jsp"%>

</body>
</html>
