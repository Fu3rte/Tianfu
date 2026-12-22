<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="java.util.List,bean.Inventory,bean.Product"%>
<%
	String ctx = request.getContextPath();
	List<Inventory> inventoryList = (List<Inventory>) request.getAttribute("inventoryList");
	String error = (String) request.getAttribute("error");
	String code = (String) request.getAttribute("code");
	String name = (String) request.getAttribute("name");
	String category = (String) request.getAttribute("category");
	String unit = (String) request.getAttribute("unit");
	String qty = (String) request.getAttribute("qty");
	String purchasePrice = (String) request.getAttribute("purchasePrice");
	String amount = (String) request.getAttribute("amount");
	String[] categories = (String[]) request.getAttribute("categories");
	if (categories == null) categories = Product.CATEGORIES;
	Boolean canExportInventory = (Boolean) request.getAttribute("canExportInventory");
	if (code == null) code = "";
	if (name == null) name = "";
	if (category == null) category = "";
	if (unit == null) unit = "";
	if (qty == null) qty = "";
	if (purchasePrice == null) purchasePrice = "";
	if (amount == null) amount = "";
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>库存查询 - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card wide">
	<h1>库存查询</h1>
	<% if (error != null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>
	<form class="search-form" action="<%=ctx%>/inventory" method="get">
		<label>商品编号 <input type="text" name="code" value="<%=(code)%>" maxlength="10" size="7"></label>
		<label>商品名称 <input type="text" name="name" value="<%=(name)%>" maxlength="100" size="10"></label>
		<label>分类
			<select name="category">
				<option value="">全部</option>
				<% for (String c : categories) { %>
				<option value="<%=c%>" <%=c.equals(category) ? "selected" : ""%>><%=c%></option>
				<% } %>
			</select>
		</label>
		<label>单位 <input type="text" name="unit" value="<%=(unit)%>" maxlength="10" size="5"></label>
		<label>库存数量 <input type="text" name="qty" value="<%=(qty)%>" size="5"></label>
		<label>采购价 <input type="text" name="purchasePrice" value="<%=(purchasePrice)%>" size="5"></label>
		<label>库存金额 <input type="text" name="amount" value="<%=(amount)%>" size="6"></label>
		<button type="submit">查 询</button>
		<a class="link" href="<%=ctx%>/inventory">重置</a>
		<% if (Boolean.TRUE.equals(canExportInventory)) { %>
		<a class="link" href="<%=ctx%>/inventory?action=export">导出库存TXT</a>
		<% } %>
	</form>

	<table class="list">
		<thead>
			<tr>
				<th>商品编号</th>
				<th>商品名称</th>
				<th>分类</th>
				<th>单位</th>
				<th>库存数量</th>
				<th>采购价</th>
				<th>库存金额</th>
			</tr>
		</thead>
		<tbody>
		<%
		if (inventoryList == null || inventoryList.isEmpty()) {
		%>
			<tr><td colspan="7" class="empty">没有查询到库存</td></tr>
		<%
		} else {
			for (Inventory i : inventoryList) {
		%>
			<tr>
				<td><%=(i.getProductCode())%></td>
				<td><%=(i.getProductName())%></td>
				<td><%=(i.getCategory())%></td>
				<td><%=(i.getUnit())%></td>
				<td><%=i.getQuantity()%></td>
				<td><%=i.getPurchasePrice() == null ? "" : i.getPurchasePrice().toPlainString()%></td>
				<td><%=i.getInventoryValue().toPlainString()%></td>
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
