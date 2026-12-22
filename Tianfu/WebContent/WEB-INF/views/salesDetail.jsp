<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="java.util.List,bean.Employee,bean.SalesOrder,bean.SalesOrderItem"%>
<%
	String ctx = request.getContextPath();
	SalesOrder o = (SalesOrder) request.getAttribute("order");
	String error = (String) request.getAttribute("error");
	String errorField = (String) request.getAttribute("errorField");
	String formEmployeeId = (String) request.getAttribute("formEmployeeId");
	String selectedEmployeeId = formEmployeeId != null ? formEmployeeId
			: (o != null && o.getShipAssigneeId() != null ? String.valueOf(o.getShipAssigneeId()) : "");
	String msg = request.getParameter("msg");
	String notice = null;
	if ("added".equals(msg)) notice = "门店要货单新增成功";
	else if ("shipped".equals(msg)) notice = "门店要货单配送出库成功";
	else if ("assigned".equals(msg)) notice = "发货人指派成功";
	if (o == null) {
		o = new SalesOrder();
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>门店要货单详情 - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card wide">
	<h1>门店要货单详情</h1>
	<p class="hint">单号：<%=(o.getOrderNo())%></p>

	<% if (error != null && errorField == null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>
	<% if (notice != null) { %>
	<div class="msg ok"><%=(notice)%></div>
	<% } %>

	<table class="info">
		<tr><td class="k">门店</td><td><%=(o.getStoreName())%></td></tr>
		<tr><td class="k">状态</td><td><%=(o.getStatusLabel())%></td><td class="k">总金额</td><td><%=o.getTotalAmount() == null ? "" : o.getTotalAmount().toPlainString()%></td></tr>
		<tr><td class="k">创建人</td><td><%=(o.getCreatedByName())%></td><td class="k">负责人</td><td><%=o.getAssigneeName() == null ? "" : (o.getAssigneeName())%></td></tr>
		<tr><td class="k">发货人</td><td><%=o.getShipAssigneeName() == null ? "未指派" : (o.getShipAssigneeName())%></td><td class="k">出库人</td><td><%=o.getShippedByName() == null ? "" : (o.getShippedByName())%></td></tr>
		<tr><td class="k">创建时间</td><td><%=o.getCreatedAt() == null ? "" : o.getCreatedAt().toString()%></td><td class="k">出库时间</td><td><%=o.getShippedAt() == null ? "" : o.getShippedAt().toString()%></td></tr>
		<tr><td class="k">备注</td><td colspan="3"><%=(o.getRemark())%></td></tr>
	</table>

	<h1 style="margin-top:22px;font-size:17px;">商品明细</h1>
	<table class="list">
		<thead>
			<tr>
				<th>商品编号</th>
				<th>商品名称</th>
				<th>单位</th>
				<th>数量</th>
				<th>单价</th>
				<th>金额</th>
			</tr>
		</thead>
		<tbody>
		<%
		if (o.getItems() == null || o.getItems().isEmpty()) {
		%>
			<tr><td colspan="6" class="empty">没有商品明细</td></tr>
		<%
		} else {
			for (SalesOrderItem item : o.getItems()) {
		%>
			<tr>
				<td><%=(item.getProductCode())%></td>
				<td><%=(item.getProductName())%></td>
				<td><%=(item.getUnit())%></td>
				<td><%=item.getQuantity()%></td>
				<td><%=item.getPrice() == null ? "" : item.getPrice().toPlainString()%></td>
				<td><%=item.getAmount() == null ? "" : item.getAmount().toPlainString()%></td>
			</tr>
		<%
			}
		}
		%>
		</tbody>
	</table>

	<div class="search-form">
		<% if (o.isAssignable()) {
			List<Employee> shipAssignees = (List<Employee>) request.getAttribute("shipAssignees");
		%>
		<form class="inline-form" action="<%=ctx%>/sales" method="post">
			<input type="hidden" name="action" value="assign">
			<input type="hidden" name="id" value="<%=o.getId()%>">
			<select id="employeeId" name="employeeId">
				<option value="">选择仓管员</option>
				<%
				if (shipAssignees != null) {
					for (Employee emp : shipAssignees) {
				%>
				<option value="<%=emp.getId()%>" <%=selectedEmployeeId.equals(String.valueOf(emp.getId())) ? "selected" : ""%>><%=(emp.getName())%></option>
				<%
					}
				}
				%>
			</select>
			<span class="tip" id="tipEmployeeId"><%= "employeeId".equals(errorField) ? (error) : "" %></span>
			<button type="submit" class="btn-small">指派发货</button>
		</form>
		<% } %>
		<% if (o.isShippable()) { %>
		<form class="inline-form" action="<%=ctx%>/sales" method="post">
			<input type="hidden" name="action" value="ship">
			<input type="hidden" name="id" value="<%=o.getId()%>">
			<button type="submit">确认配送出库</button>
		</form>
		<% } %>
		<% if (o.isDeletable()) { %>
		<form class="inline-form" action="<%=ctx%>/sales" method="post">
			<input type="hidden" name="action" value="delete">
			<input type="hidden" name="id" value="<%=o.getId()%>">
			<button type="submit" class="btn-danger btn-small">删除要货单</button>
		</form>
		<% } %>
	</div>

	<div class="menu">
		<a href="<%=ctx%>/sales">返回门店要货单列表</a>
	</div>
</div>

<%@ include file="footer.jsp"%>

</body>
</html>
