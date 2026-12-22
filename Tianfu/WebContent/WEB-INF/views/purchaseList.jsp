<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="java.util.List,java.net.URLEncoder,bean.PurchaseOrder,bean.Supplier,bean.Product,bean.Employee"%>
<%
	String ctx = request.getContextPath();
	List<PurchaseOrder> orders = (List<PurchaseOrder>) request.getAttribute("orders");
	List<Supplier> suppliers = (List<Supplier>) request.getAttribute("suppliers");
	List<Product> products = (List<Product>) request.getAttribute("products");
	List<Employee> creatorOptions = (List<Employee>) request.getAttribute("creatorOptions");
	List<Employee> assigneeOptions = (List<Employee>) request.getAttribute("assigneeOptions");
	List<Employee> receiverOptions = (List<Employee>) request.getAttribute("receiverOptions");
	String error = (String) request.getAttribute("error");
	String orderNo = (String) request.getAttribute("orderNo");
	String remark = (String) request.getAttribute("remark");
	Integer supplierId = (Integer) request.getAttribute("supplierId");
	Integer productId = (Integer) request.getAttribute("productId");
	String status = (String) request.getAttribute("status");
	String qty = (String) request.getAttribute("qty");
	String amount = (String) request.getAttribute("amount");
	Integer creatorId = (Integer) request.getAttribute("creatorId");
	Integer assigneeId = (Integer) request.getAttribute("assigneeId");
	Integer receiveAssigneeId = (Integer) request.getAttribute("receiveAssigneeId");
	String receivedDate = (String) request.getAttribute("receivedDate");
	if (orderNo == null) orderNo = "";
	if (remark == null) remark = "";
	if (status == null) status = "";
	if (qty == null) qty = "";
	if (amount == null) amount = "";
	if (receivedDate == null) receivedDate = "";
	String msg = request.getParameter("msg");
	Boolean canCreatePurchase = (Boolean) request.getAttribute("canCreatePurchase");
	Boolean canExportPurchase = (Boolean) request.getAttribute("canExportPurchase");
	String notice = "deleted".equals(msg) ? "采购单已删除" : null;
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>采购单 - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card wide">
	<h1>采购单</h1>
	<% if (error != null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>
	<% if (notice != null) { %>
	<div class="msg ok"><%=(notice)%></div>
	<% } %>

	<form class="search-form" action="<%=ctx%>/purchase" method="get">
		<label>单号 <input type="text" name="orderNo" value="<%=(orderNo)%>" maxlength="40" size="14"></label>
		<label>备注 <input type="text" name="remark" value="<%=(remark)%>" maxlength="200" size="10"></label>
		<label>供应商
			<select name="supplierId">
				<option value="">全部</option>
				<%
				if (suppliers != null) {
					for (Supplier s : suppliers) {
				%>
				<option value="<%=s.getId()%>" <%=supplierId != null && supplierId.intValue() == s.getId() ? "selected" : ""%>><%=(s.getName())%></option>
				<%
					}
				}
				%>
			</select>
		</label>
		<label>商品
			<select name="productId">
				<option value="">全部</option>
				<%
				if (products != null) {
					for (Product p : products) {
				%>
				<option value="<%=p.getId()%>" <%=productId != null && productId.intValue() == p.getId() ? "selected" : ""%>><%=(p.getName())%></option>
				<%
					}
				}
				%>
			</select>
		</label>
		<label>数量 <input type="text" name="qty" value="<%=(qty)%>" size="5"></label>
		<label>金额 <input type="text" name="amount" value="<%=(amount)%>" size="6"></label>
		<label>状态
			<select name="status">
				<option value="">全部</option>
				<option value="PENDING_RECEIPT" <%= "PENDING_RECEIPT".equals(status) ? "selected" : ""%>>待收货</option>
				<option value="RECEIVED" <%= "RECEIVED".equals(status) ? "selected" : ""%>>已入库</option>
			</select>
		</label>
		<label>创建人
			<select name="creatorId">
				<option value="">全部</option>
				<%
				if (creatorOptions != null) {
					for (Employee e : creatorOptions) {
				%>
				<option value="<%=e.getId()%>" <%=creatorId != null && creatorId.intValue() == e.getId() ? "selected" : ""%>><%=(e.getName())%></option>
				<%
					}
				}
				%>
			</select>
		</label>
		<label>负责人
			<select name="assigneeId">
				<option value="">全部</option>
				<%
				if (assigneeOptions != null) {
					for (Employee e : assigneeOptions) {
				%>
				<option value="<%=e.getId()%>" <%=assigneeId != null && assigneeId.intValue() == e.getId() ? "selected" : ""%>><%=(e.getName())%></option>
				<%
					}
				}
				%>
			</select>
		</label>
		<label>收货人
			<select name="receiveAssigneeId">
				<option value="">全部</option>
				<%
				if (receiverOptions != null) {
					for (Employee e : receiverOptions) {
				%>
				<option value="<%=e.getId()%>" <%=receiveAssigneeId != null && receiveAssigneeId.intValue() == e.getId() ? "selected" : ""%>><%=(e.getName())%></option>
				<%
					}
				}
				%>
			</select>
		</label>
		<label>入库时间 <input type="date" name="receivedDate" value="<%=(receivedDate)%>"></label>
		<button type="submit">查 询</button>
		<a class="link" href="<%=ctx%>/purchase">重置</a>
		<% if (Boolean.TRUE.equals(canCreatePurchase)) { %>
		<a class="link" href="<%=ctx%>/purchase?action=add">新增采购单</a>
		<% } %>
		<% if (Boolean.TRUE.equals(canExportPurchase)) { %>
		<a class="link" href="<%=ctx%>/purchase?action=export&orderNo=<%=URLEncoder.encode(orderNo, "UTF-8")%>&remark=<%=URLEncoder.encode(remark, "UTF-8")%>&supplierId=<%=supplierId == null ? "" : supplierId%>&status=<%=URLEncoder.encode(status, "UTF-8")%>">导出采购单TXT</a>
		<% } %>
	</form>

	<table class="list">
		<thead>
			<tr>
				<th>单号</th>
				<th>供应商</th>
				<th>商品</th>
				<th>数量</th>
				<th>金额</th>
				<th>状态</th>
				<th>创建人</th>
				<th>负责人</th>
				<th>收货人</th>
				<th>备注</th>
				<th>创建时间</th>
				<th>操作</th>
			</tr>
		</thead>
		<tbody>
		<%
		if (orders == null || orders.isEmpty()) {
		%>
			<tr><td colspan="12" class="empty">没有查询到采购单</td></tr>
		<%
		} else {
			for (PurchaseOrder o : orders) {
		%>
			<tr>
				<td><%=(o.getOrderNo())%></td>
				<td><%=(o.getSupplierName())%></td>
				<td><%=(o.getFirstProductName())%></td>
				<td><%=o.getTotalQuantity()%></td>
				<td><%=o.getTotalAmount() == null ? "" : o.getTotalAmount().toPlainString()%></td>
				<td><%=(o.getStatusLabel())%></td>
				<td><%=(o.getCreatedByName())%></td>
				<td><%=o.getAssigneeName() == null ? "" : (o.getAssigneeName())%></td>
				<td><%=o.getReceiveAssigneeName() == null ? "未指派" : (o.getReceiveAssigneeName())%></td>
				<td><%=(o.getRemark())%></td>
				<td><%=o.getCreatedAt() == null ? "" : o.getCreatedAt().toString()%></td>
				<td class="ops">
					<a class="link" href="<%=ctx%>/purchase?action=detail&id=<%=o.getId()%>">查看</a>
					<% if (o.isDeletable()) { %>
					<form class="inline-form" action="<%=ctx%>/purchase" method="post">
						<input type="hidden" name="action" value="delete">
						<input type="hidden" name="id" value="<%=o.getId()%>">
						<button type="submit" class="btn-danger btn-small">删除</button>
					</form>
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
