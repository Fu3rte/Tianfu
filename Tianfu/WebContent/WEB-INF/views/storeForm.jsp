<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="bean.Store"%>
<%
	String ctx = request.getContextPath();
	Store s = (Store) request.getAttribute("store");
	String error = (String) request.getAttribute("error");
	String errorField = (String) request.getAttribute("errorField");
	if (s == null) {
		s = new Store();
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title><%=s.getId() > 0 ? "修改门店" : "新增门店"%> - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
<script src="<%=ctx%>/js/check.js?v=5"></script>
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card">
	<h1><%=s.getId() > 0 ? "修改门店" : "新增门店"%></h1>
	<% if (error != null && errorField == null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>

	<form action="<%=ctx%>/stores" method="post" onsubmit="return checkStoreForm()">
		<input type="hidden" name="action" value="save">
		<input type="hidden" name="id" value="<%=s.getId()%>">
		<div class="row">
			<label>门店编号</label>
			<div class="readonly"><%=s.getId() > 0 ? (s.getCode()) : "保存后由系统自动生成"%></div>
		</div>
		<div class="row">
			<label for="name">门店名称</label>
			<input type="text" id="name" name="name" value="<%=s.getName() == null ? "" : s.getName()%>" maxlength="100"
				onblur="checkRequiredField('name', 'tipName', '门店名称')">
			<span class="tip" id="tipName"><%= "name".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="region">区域</label>
			<input type="text" id="region" name="region" value="<%=s.getRegion() == null ? "" : s.getRegion()%>" maxlength="50"
				onblur="checkRequiredField('region', 'tipRegion', '区域')">
			<span class="tip" id="tipRegion"><%= "region".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="address">地址</label>
			<input type="text" id="address" name="address" value="<%=s.getAddress() == null ? "" : s.getAddress()%>" maxlength="200"
				onblur="checkRequiredField('address', 'tipAddress', '地址')">
			<span class="tip" id="tipAddress"><%= "address".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="contact">联系人</label>
			<input type="text" id="contact" name="contact" value="<%=s.getContact() == null ? "" : s.getContact()%>" maxlength="50"
				onblur="checkRequiredField('contact', 'tipContact', '联系人')">
			<span class="tip" id="tipContact"><%= "contact".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="phone">电话</label>
			<input type="text" id="phone" name="phone" value="<%=s.getPhone() == null ? "" : s.getPhone()%>" maxlength="20"
				onblur="checkRequiredField('phone', 'tipPhone', '联系电话')">
			<span class="tip" id="tipPhone"><%= "phone".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row actions">
			<button type="submit">保 存</button>
			<a class="link" href="<%=ctx%>/stores">返回列表</a>
		</div>
	</form>
</div>

<%@ include file="footer.jsp"%>

</body>
</html>
