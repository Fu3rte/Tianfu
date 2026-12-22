<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="java.util.List,bean.Supplier"%>
<%
	String ctx = request.getContextPath();
	List<Supplier> suppliers = (List<Supplier>) request.getAttribute("suppliers");
	String error = (String) request.getAttribute("error");
	String name = (String) request.getAttribute("name");
	String contact = (String) request.getAttribute("contact");
	String phone = (String) request.getAttribute("phone");
	String address = (String) request.getAttribute("address");
	String status = (String) request.getAttribute("status");
	if (name == null) name = "";
	if (contact == null) contact = "";
	if (phone == null) phone = "";
	if (address == null) address = "";
	if (status == null) status = "";
	String msg = request.getParameter("msg");
	Boolean canManageSuppliers = (Boolean) request.getAttribute("canManageSuppliers");
	Boolean canImportMasterData = (Boolean) request.getAttribute("canImportMasterData");
	String notice = null;
	if ("added".equals(msg)) notice = "供应商新增成功";
	else if ("updated".equals(msg)) notice = "供应商修改成功";
	else if ("disabled".equals(msg)) notice = "供应商已停用";
	else if ("imported".equals(msg)) notice = "供应商导入成功，共 " + request.getParameter("count") + " 条";
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>供应商管理 - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card wide">
	<h1>供应商管理</h1>
	<p class="hint">TXT导入</p>

	<% if (error != null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>
	<% if (notice != null) { %>
	<div class="msg ok"><%=(notice)%></div>
	<% } %>

	<form class="search-form" action="<%=ctx%>/suppliers" method="get">
		<label>名称 <input type="text" name="name" value="<%=(name)%>" maxlength="100" size="12"></label>
		<label>联系人 <input type="text" name="contact" value="<%=(contact)%>" maxlength="50" size="8"></label>
		<label>电话 <input type="text" name="phone" value="<%=(phone)%>" maxlength="20" size="10"></label>
		<label>地址 <input type="text" name="address" value="<%=(address)%>" maxlength="200" size="12"></label>
		<label>状态
			<select name="status">
				<option value="">全部</option>
				<option value="ACTIVE" <%= "ACTIVE".equals(status) ? "selected" : ""%>>启用</option>
				<option value="DISABLED" <%= "DISABLED".equals(status) ? "selected" : ""%>>停用</option>
			</select>
		</label>
		<button type="submit">查 询</button>
		<a class="link" href="<%=ctx%>/suppliers">重置</a>
		<% if (Boolean.TRUE.equals(canManageSuppliers)) { %>
		<a class="link" href="<%=ctx%>/suppliers?action=add">新增供应商</a>
		<% } %>
	</form>

	<% if (Boolean.TRUE.equals(canImportMasterData)) { %>
	<form class="search-form" action="<%=ctx%>/suppliers" method="post" enctype="multipart/form-data">
		<input type="hidden" name="action" value="import">
		<label>TXT导入 <input type="file" name="file" accept=".txt,text/plain"></label>
		<button type="submit">导 入</button>
	</form>
	<% } %>

	<table class="list">
		<thead>
			<tr>
				<th>供应商名称</th>
				<th>联系人</th>
				<th>电话</th>
				<th>地址</th>
				<th>状态</th>
				<th>操作</th>
			</tr>
		</thead>
		<tbody>
		<%
		if (suppliers == null || suppliers.isEmpty()) {
		%>
			<tr><td colspan="6" class="empty">没有查询到供应商</td></tr>
		<%
		} else {
			for (Supplier s : suppliers) {
		%>
			<tr>
				<td><%=(s.getName())%></td>
				<td><%=(s.getContact())%></td>
				<td><%=(s.getPhone())%></td>
				<td><%=(s.getAddress())%></td>
				<td><%=(s.getStatusLabel())%></td>
				<td class="ops">
					<% if (Boolean.TRUE.equals(canManageSuppliers)) { %>
					<a class="link" href="<%=ctx%>/suppliers?action=edit&id=<%=s.getId()%>">修改</a>
					<% if ("ACTIVE".equals(s.getStatus())) { %>
					<form class="inline-form" action="<%=ctx%>/suppliers" method="post">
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
