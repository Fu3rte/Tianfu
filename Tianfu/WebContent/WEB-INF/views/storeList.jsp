<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="java.util.List,bean.Store"%>
<%
	String ctx = request.getContextPath();
	List<Store> stores = (List<Store>) request.getAttribute("stores");
	String error = (String) request.getAttribute("error");
	String code = (String) request.getAttribute("code");
	String name = (String) request.getAttribute("name");
	String region = (String) request.getAttribute("region");
	String address = (String) request.getAttribute("address");
	String contact = (String) request.getAttribute("contact");
	String phone = (String) request.getAttribute("phone");
	String status = (String) request.getAttribute("status");
	if (code == null) code = "";
	if (name == null) name = "";
	if (region == null) region = "";
	if (address == null) address = "";
	if (contact == null) contact = "";
	if (phone == null) phone = "";
	if (status == null) status = "";
	String msg = request.getParameter("msg");
	Boolean canManageStores = (Boolean) request.getAttribute("canManageStores");
	String notice = null;
	if ("added".equals(msg)) notice = "门店新增成功";
	else if ("updated".equals(msg)) notice = "门店修改成功";
	else if ("disabled".equals(msg)) notice = "门店已停用";
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>门店管理 - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card wide">
	<h1>门店管理</h1>
	<% if (error != null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>
	<% if (notice != null) { %>
	<div class="msg ok"><%=(notice)%></div>
	<% } %>

	<form class="search-form" action="<%=ctx%>/stores" method="get">
		<label>编号 <input type="text" name="code" value="<%=(code)%>" maxlength="10" size="7"></label>
		<label>名称 <input type="text" name="name" value="<%=(name)%>" maxlength="100" size="10"></label>
		<label>区域 <input type="text" name="region" value="<%=(region)%>" maxlength="50" size="8"></label>
		<label>地址 <input type="text" name="address" value="<%=(address)%>" maxlength="200" size="12"></label>
		<label>联系人 <input type="text" name="contact" value="<%=(contact)%>" maxlength="50" size="8"></label>
		<label>电话 <input type="text" name="phone" value="<%=(phone)%>" maxlength="20" size="10"></label>
		<label>状态
			<select name="status">
				<option value="">全部</option>
				<option value="ACTIVE" <%= "ACTIVE".equals(status) ? "selected" : ""%>>启用</option>
				<option value="DISABLED" <%= "DISABLED".equals(status) ? "selected" : ""%>>停用</option>
			</select>
		</label>
		<button type="submit">查 询</button>
		<a class="link" href="<%=ctx%>/stores">重置</a>
		<% if (Boolean.TRUE.equals(canManageStores)) { %>
		<a class="link" href="<%=ctx%>/stores?action=add">新增门店</a>
		<% } %>
	</form>

	<table class="list">
		<thead>
			<tr>
				<th>编号</th>
				<th>门店名称</th>
				<th>区域</th>
				<th>联系人</th>
				<th>电话</th>
				<th>状态</th>
				<th>操作</th>
			</tr>
		</thead>
		<tbody>
		<%
		if (stores == null || stores.isEmpty()) {
		%>
			<tr><td colspan="7" class="empty">没有查询到门店</td></tr>
		<%
		} else {
			for (Store s : stores) {
		%>
			<tr>
				<td><%=(s.getCode())%></td>
				<td><%=(s.getName())%></td>
				<td><%=(s.getRegion())%></td>
				<td><%=(s.getContact())%></td>
				<td><%=(s.getPhone())%></td>
				<td><%=(s.getStatusLabel())%></td>
				<td class="ops">
					<% if (Boolean.TRUE.equals(canManageStores)) { %>
					<a class="link" href="<%=ctx%>/stores?action=edit&id=<%=s.getId()%>">修改</a>
					<% if ("ACTIVE".equals(s.getStatus())) { %>
					<form class="inline-form" action="<%=ctx%>/stores" method="post">
						<input type="hidden" name="action" value="disable">
						<input type="hidden" name="id" value="<%=s.getId()%>">
						<button type="submit" class="btn-danger btn-small">停用</button>
					</form>
					<% } %>
					<% } %>
				</td>
			</tr>
		<%
			}
		}
		%>
		</tbody>
	</table>

	<div class="menu">
		<a href="<%=ctx%>/home">返回首页</a>
	</div>
</div>

<%@ include file="footer.jsp"%>

</body>
</html>
