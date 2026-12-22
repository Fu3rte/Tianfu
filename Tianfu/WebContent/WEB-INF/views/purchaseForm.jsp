<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="java.util.List,bean.Supplier,bean.Product,bean.Employee,bean.User"%>
<%
	String ctx = request.getContextPath();
	User me = (User) session.getAttribute("user");
	List<Supplier> suppliers = (List<Supplier>) request.getAttribute("suppliers");
	List<Product> products = (List<Product>) request.getAttribute("products");
	List<Employee> assignees = (List<Employee>) request.getAttribute("assignees");
	Integer formSupplierId = (Integer) request.getAttribute("formSupplierId");
	Integer formProductId = (Integer) request.getAttribute("formProductId");
	Integer formQuantity = (Integer) request.getAttribute("formQuantity");
	String formQuantityText = (String) request.getAttribute("formQuantityText");
	if (formQuantityText == null) {
		formQuantityText = formQuantity == null ? "" : String.valueOf(formQuantity);
	}
	Integer formAssigneeId = (Integer) request.getAttribute("formAssigneeId");
	Boolean managerForm = (Boolean) request.getAttribute("managerForm");
	String formRemark = (String) request.getAttribute("formRemark");
	String error = (String) request.getAttribute("error");
	String errorField = (String) request.getAttribute("errorField");
	if (formRemark == null) formRemark = "";
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>新增采购单 - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
<script src="<%=ctx%>/js/check.js?v=5"></script>
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card">
	<h1>新增采购单</h1>
	<% if (error != null && errorField == null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>

	<form action="<%=ctx%>/purchase" method="post" onsubmit="return checkPurchaseForm()">
		<input type="hidden" name="action" value="save">
		<div class="row">
			<label for="supplierId">供应商</label>
			<select id="supplierId" name="supplierId" onblur="checkRequiredField('supplierId', 'tipSupplierId', '供应商')">
				<option value="">请选择</option>
				<%
				if (suppliers != null) {
					for (Supplier s : suppliers) {
				%>
				<option value="<%=s.getId()%>" <%=formSupplierId != null && formSupplierId.intValue() == s.getId() ? "selected" : ""%>><%=(s.getName())%></option>
				<%
					}
				}
				%>
			</select>
			<span class="tip" id="tipSupplierId"><%= "supplierId".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="productId">商品</label>
			<select id="productId" name="productId" onblur="checkRequiredField('productId', 'tipProductId', '商品')">
				<option value="">请选择</option>
				<%
				if (products != null) {
					for (Product p : products) {
				%>
				<option value="<%=p.getId()%>" <%=formProductId != null && formProductId.intValue() == p.getId() ? "selected" : ""%>><%=(p.getName())%>（<%=p.getPurchasePrice() == null ? "" : p.getPurchasePrice().toPlainString()%>元）</option>
				<%
					}
				}
				%>
			</select>
			<span class="tip" id="tipProductId"><%= "productId".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="quantity">数量</label>
			<input type="text" id="quantity" name="quantity" value="<%=formQuantityText%>" maxlength="8"
				onblur="checkQuantityForm('quantity', 'tipQuantity')">
			<span class="tip" id="tipQuantity"><%= "quantity".equals(errorField) ? (error) : "" %></span>
		</div>
		<% if (Boolean.TRUE.equals(managerForm)) { %>
		<div class="row">
			<label for="assigneeId">负责人</label>
			<select id="assigneeId" name="assigneeId" onblur="checkRequiredField('assigneeId', 'tipAssigneeId', '负责人')">
				<option value="">请选择</option>
				<%
				if (assignees != null) {
					for (Employee e : assignees) {
				%>
				<option value="<%=e.getId()%>" <%=formAssigneeId != null && formAssigneeId.intValue() == e.getId() ? "selected" : ""%>><%=(e.getName())%></option>
				<%
					}
				}
				%>
			</select>
			<span class="tip" id="tipAssigneeId"><%= "assigneeId".equals(errorField) ? (error) : "" %></span>
		</div>
		<% } else { %>
		<input type="hidden" name="assigneeId" value="<%=me.getEmployeeId()%>">
		<% } %>
		<div class="row">
			<label for="remark">备注</label>
			<input type="text" id="remark" name="remark" value="<%=(formRemark)%>" maxlength="200">
		</div>
		<div class="row actions">
			<button type="submit">保 存</button>
			<a class="link" href="<%=ctx%>/purchase">返回列表</a>
		</div>
	</form>
</div>

<%@ include file="footer.jsp"%>

</body>
</html>
