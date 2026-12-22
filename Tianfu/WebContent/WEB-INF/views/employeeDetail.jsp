<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="java.text.SimpleDateFormat,bean.Employee,bean.EmploymentHistory"%>
<%
	String ctx = request.getContextPath();
	Employee e = (Employee) request.getAttribute("employee");
	String error = (String) request.getAttribute("error");
	if (e == null) {
		e = new Employee();
	}
	SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>员工详情 - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card wide">
	<h1>员工详情</h1>
	<p class="hint"><%=(e.getName())%>（<%=(e.getEmployeeNo())%>）</p>

	<% if (error != null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>

	<table class="info">
		<tr><td class="k">工号</td><td><%=(e.getEmployeeNo())%></td><td class="k">姓名</td><td><%=(e.getName())%></td></tr>
		<tr><td class="k">部门</td><td><%=(e.getDepartmentName())%></td><td class="k">角色</td><td><%=(e.getRoleLabel())%></td></tr>
		<tr><td class="k">手机</td><td><%=(e.getPhone())%></td><td class="k">邮箱</td><td><%=(e.getEmail())%></td></tr>
		<tr><td class="k">员工状态</td><td><%=(e.getStatusLabel())%></td><td class="k">账号状态</td><td><%=(e.getAccountStatusLabel())%></td></tr>
		<tr><td class="k">用户名</td><td><%=e.hasAccount() ? (e.getAccountUsername()) : "未创建账号"%></td><td class="k">入职日期</td><td><%=e.getHireDate() == null ? "" : e.getHireDate().toString()%></td></tr>
		<tr><td class="k">离职日期</td><td><%=e.getLeaveDate() == null ? "" : e.getLeaveDate().toString()%></td><td class="k">创建时间</td><td><%=e.getCreatedAt() == null ? "" : sdf.format(e.getCreatedAt())%></td></tr>
	</table>

	<% if (e.isEditable()) { %>
	<div class="search-form">
		<a class="link" href="<%=ctx%>/employees?action=edit&id=<%=e.getId()%>">修改员工</a>
		<% if ("LEFT".equals(e.getStatus())) { %>
		<form class="inline-form" action="<%=ctx%>/employees" method="post">
			<input type="hidden" name="action" value="rehire">
			<input type="hidden" name="id" value="<%=e.getId()%>">
			<button type="submit" class="btn-small">复职</button>
		</form>
		<% } else { %>
		<form class="inline-form" action="<%=ctx%>/employees" method="post">
			<input type="hidden" name="action" value="disable">
			<input type="hidden" name="id" value="<%=e.getId()%>">
			<button type="submit" class="btn-danger btn-small">办理离职</button>
		</form>
		<% } %>
	</div>
	<% } %>

	<h1 style="margin-top:22px;font-size:17px;">入职、离职、复职记录</h1>
	<table class="list">
		<thead>
			<tr>
				<th>时间</th>
				<th>类型</th>
				<th>部门</th>
				<th>操作人</th>
				<th>备注</th>
			</tr>
		</thead>
		<tbody>
		<%
		if (e.getHistory() == null || e.getHistory().isEmpty()) {
		%>
			<tr><td colspan="5" class="empty">暂无履历记录</td></tr>
		<%
		} else {
			for (EmploymentHistory h : e.getHistory()) {
		%>
			<tr>
				<td><%=h.getEventDate() == null ? "" : sdf.format(h.getEventDate())%></td>
				<td><%=(h.getEventLabel())%></td>
				<td><%=(h.getDepartmentName())%></td>
				<td><%=(h.getOperatorName())%></td>
				<td><%=(h.getRemark())%></td>
			</tr>
		<%
			}
		}
		%>
		</tbody>
	</table>

	<div class="menu">
		<a href="<%=ctx%>/employees">返回员工列表</a>
	</div>
</div>

<%@ include file="footer.jsp"%>

</body>
</html>
