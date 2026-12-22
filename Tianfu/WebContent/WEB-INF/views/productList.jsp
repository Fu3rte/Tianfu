<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="java.util.List,bean.Product"%>
<%
	String ctx = request.getContextPath();
	List<Product> products = (List<Product>) request.getAttribute("products");
	String error = (String) request.getAttribute("error");
	String code = (String) request.getAttribute("code");
	String name = (String) request.getAttribute("name");
	String category = (String) request.getAttribute("category");
	String unit = (String) request.getAttribute("unit");
	String purchasePrice = (String) request.getAttribute("purchasePrice");
	String salePrice = (String) request.getAttribute("salePrice");
	String status = (String) request.getAttribute("status");
	String[] categories = (String[]) request.getAttribute("categories");
	if (categories == null) categories = Product.CATEGORIES;
	if (code == null) code = "";
	if (name == null) name = "";
	if (category == null) category = "";
	if (unit == null) unit = "";
	if (purchasePrice == null) purchasePrice = "";
	if (salePrice == null) salePrice = "";
	if (status == null) status = "";
	String msg = request.getParameter("msg");
	Boolean canManageProducts = (Boolean) request.getAttribute("canManageProducts");
	Boolean canImportMasterData = (Boolean) request.getAttribute("canImportMasterData");
	String notice = null;
	if ("added".equals(msg)) notice = "商品新增成功";
	else if ("updated".equals(msg)) notice = "商品修改成功";
	else if ("disabled".equals(msg)) notice = "商品已停用";
	else if ("imported".equals(msg)) notice = "商品导入成功，共 " + request.getParameter("count") + " 条";
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>商品资料 - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card wide">
	<h1>商品资料</h1>
	<p class="hint">TXT导入</p>

	<% if (error != null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>
	<% if (notice != null) { %>
	<div class="msg ok"><%=(notice)%></div>
	<% } %>

	<form class="search-form" action="<%=ctx%>/products" method="get">
		<label>编号 <input type="text" name="code" value="<%=(code)%>" maxlength="10" size="7"></label>
		<label>名称 <input type="text" name="name" value="<%=(name)%>" maxlength="100" size="12"></label>
		<label>分类
			<select name="category">
				<option value="">全部</option>
				<% for (String c : categories) { %>
				<option value="<%=c%>" <%=c.equals(category) ? "selected" : ""%>><%=c%></option>
				<% } %>
			</select>
		</label>
		<label>单位 <input type="text" name="unit" value="<%=(unit)%>" maxlength="10" size="5"></label>
		<label>采购价 <input type="text" name="purchasePrice" value="<%=(purchasePrice)%>" size="5"></label>
		<label>零售价 <input type="text" name="salePrice" value="<%=(salePrice)%>" size="5"></label>
		<label>状态
			<select name="status">
				<option value="">全部</option>
				<option value="ACTIVE" <%= "ACTIVE".equals(status) ? "selected" : ""%>>上架</option>
				<option value="DISABLED" <%= "DISABLED".equals(status) ? "selected" : ""%>>停用</option>
			</select>
		</label>
		<button type="submit">查 询</button>
		<a class="link" href="<%=ctx%>/products">重置</a>
		<% if (Boolean.TRUE.equals(canManageProducts)) { %>
		<a class="link" href="<%=ctx%>/products?action=add">新增商品</a>
		<% } %>
	</form>

	<% if (Boolean.TRUE.equals(canImportMasterData)) { %>
	<form class="search-form" action="<%=ctx%>/products" method="post" enctype="multipart/form-data">
		<input type="hidden" name="action" value="import">
		<label>TXT导入 <input type="file" name="file" accept=".txt,text/plain"></label>
		<button type="submit">导 入</button>
	</form>
	<% } %>

	<table class="list">
		<thead>
			<tr>
				<th>商品编号</th>
				<th>商品名称</th>
				<th>分类</th>
				<th>单位</th>
				<th>采购价</th>
				<th>零售价</th>
				<th>状态</th>
				<th>操作</th>
			</tr>
		</thead>
		<tbody>
		<%
		if (products == null || products.isEmpty()) {
		%>
			<tr><td colspan="8" class="empty">没有查询到商品</td></tr>
		<%
		} else {
			for (Product p : products) {
		%>
			<tr>
				<td><%=(p.getCode())%></td>
				<td><%=(p.getName())%></td>
				<td><%=(p.getCategory())%></td>
				<td><%=(p.getUnit())%></td>
				<td><%=p.getPurchasePrice() == null ? "" : p.getPurchasePrice().toPlainString()%></td>
				<td><%=p.getSalePrice() == null ? "" : p.getSalePrice().toPlainString()%></td>
				<td><%=(p.getStatusLabel())%></td>
				<td class="ops">
					<% if (Boolean.TRUE.equals(canManageProducts)) { %>
					<a class="link" href="<%=ctx%>/products?action=edit&id=<%=p.getId()%>">修改</a>
					<% if ("ACTIVE".equals(p.getStatus())) { %>
					<form class="inline-form" action="<%=ctx%>/products" method="post">
						<input type="hidden" name="action" value="disable">
						<input type="hidden" name="id" value="<%=p.getId()%>">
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
