<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="bean.Product"%>
<%
	String ctx = request.getContextPath();
	Product p = (Product) request.getAttribute("product");
	String error = (String) request.getAttribute("error");
	String errorField = (String) request.getAttribute("errorField");
	String formPurchasePrice = (String) request.getAttribute("formPurchasePrice");
	String formSalePrice = (String) request.getAttribute("formSalePrice");
	String[] categories = (String[]) request.getAttribute("categories");
	if (categories == null) categories = Product.CATEGORIES;
	if (p == null) {
		p = new Product();
		p.setStatus("ACTIVE");
		p.setCategory("饮料");
		p.setUnit("件");
	}
	if (formPurchasePrice == null) {
		formPurchasePrice = p.getPurchasePrice() == null ? "" : p.getPurchasePrice().toPlainString();
	}
	if (formSalePrice == null) {
		formSalePrice = p.getSalePrice() == null ? "" : p.getSalePrice().toPlainString();
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title><%=p.getId() > 0 ? "修改商品" : "新增商品"%> - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
<script src="<%=ctx%>/js/check.js?v=5"></script>
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card">
	<h1><%=p.getId() > 0 ? "修改商品" : "新增商品"%></h1>
	<% if (error != null && errorField == null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>

	<form action="<%=ctx%>/products" method="post" onsubmit="return checkProductForm()">
		<input type="hidden" name="action" value="save">
		<input type="hidden" name="id" value="<%=p.getId()%>">
		<% if (p.getId() > 0) { %>
		<div class="row">
			<label>商品编号</label>
			<div class="readonly"><%=(p.getCode())%></div>
		</div>
		<% } %>
		<div class="row">
			<label for="name">商品名称</label>
			<input type="text" id="name" name="name" value="<%=p.getName() == null ? "" : p.getName()%>" maxlength="100"
				onblur="checkRequiredField('name', 'tipName', '商品名称')">
			<span class="tip" id="tipName"><%= "name".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="category">分类</label>
			<select id="category" name="category">
				<% for (String c : categories) { %>
				<option value="<%=c%>" <%=c.equals(p.getCategory()) ? "selected" : ""%>><%=c%></option>
				<% } %>
			</select>
			<span class="tip" id="tipCategory"><%= "category".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="unit">单位</label>
			<input type="text" id="unit" name="unit" value="<%=p.getUnit() == null ? "" : p.getUnit()%>" maxlength="10"
				onblur="checkRequiredField('unit', 'tipUnit', '单位')">
			<span class="tip" id="tipUnit"><%= "unit".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="purchasePrice">采购价</label>
			<input type="text" id="purchasePrice" name="purchasePrice"
				value="<%=formPurchasePrice%>" maxlength="12"
				onblur="checkPriceField('purchasePrice', 'tipPurchasePrice')">
			<span class="tip" id="tipPurchasePrice"><%= "purchasePrice".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="salePrice">零售价</label>
			<input type="text" id="salePrice" name="salePrice"
				value="<%=formSalePrice%>" maxlength="12"
				onblur="checkPriceField('salePrice', 'tipSalePrice')">
			<span class="tip" id="tipSalePrice"><%= "salePrice".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="status">状态</label>
			<select id="status" name="status">
				<option value="ACTIVE" <%= "ACTIVE".equals(p.getStatus()) ? "selected" : ""%>>上架</option>
				<option value="DISABLED" <%= "DISABLED".equals(p.getStatus()) ? "selected" : ""%>>停用</option>
			</select>
		</div>
		<div class="row actions">
			<button type="submit">保 存</button>
			<a class="link" href="<%=ctx%>/products">返回列表</a>
		</div>
	</form>
</div>

<%@ include file="footer.jsp"%>

</body>
</html>
