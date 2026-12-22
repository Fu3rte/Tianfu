<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="java.util.List,bean.HomeMenu,bean.ProfitSummary,bean.User"%>
<%
	String ctx = request.getContextPath();
	User me = (User) session.getAttribute("user");
	List<HomeMenu> menus = (List<HomeMenu>) request.getAttribute("menus");
	ProfitSummary profit = (ProfitSummary) request.getAttribute("profit");
	String profitError = (String) request.getAttribute("profitError");
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>首页 - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card wide">
	<h1>欢迎，<%=(me.getName())%></h1>
	<p class="hint">
		工号：<%=(me.getEmployeeNo())%>　角色：<%=(me.getRoleLabel())%>　
		部门：<%=(me.getDepartmentName())%>
	</p>

	<div class="home-grid">
		<% for (HomeMenu m : menus) { %>
		<a class="home-item" href="<%=m.getHref()%>">
			<b><%=(m.getTitle())%></b>
			<span><%=(m.getDescription())%></span>
		</a>
		<% } %>
	</div>

	<% if (profit != null || profitError != null) { %>
	<div class="profit-panel">
		<h2>盈利情况</h2>
		<% if (profitError != null) { %>
		<p class="hint"><%=(profitError)%></p>
		<% } %>
		<% if (profit != null) { %>
		<div class="profit-grid">
			<div class="profit-item">
				<span>累计销售额</span>
				<b>￥<%=(profit.getSalesAmount().toPlainString())%></b>
			</div>
			<div class="profit-item">
				<span>销售成本</span>
				<b>￥<%=(profit.getSalesCost().toPlainString())%></b>
			</div>
			<div class="profit-item">
				<span>毛利</span>
				<b>￥<%=(profit.getGrossProfit().toPlainString())%></b>
			</div>
			<div class="profit-item">
				<span>库存金额</span>
				<b>￥<%=(profit.getInventoryAmount().toPlainString())%></b>
			</div>
		</div>
		<% } %>
	</div>
	<% } %>

	<div class="menu">
		<a href="<%=ctx%>/profile">查看个人资料</a>
		<a href="<%=ctx%>/updateContact">修改联系方式</a>
		<a href="<%=ctx%>/updateUsername">修改用户名</a>
		<a href="<%=ctx%>/updatePassword">修改密码</a>
	</div>
</div>

<%@ include file="footer.jsp"%>

</body>
</html>
