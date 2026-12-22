<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="java.util.List,bean.Employee"%>
<%
	String ctx = request.getContextPath();
	List<Employee> hrManagers = (List<Employee>) request.getAttribute("hrManagers");
	String error = (String) request.getAttribute("error");
	String empNo = (String) request.getAttribute("empNo");
	String name = (String) request.getAttribute("name");
	String phone = (String) request.getAttribute("phone");
	String email = (String) request.getAttribute("email");
	String status = (String) request.getAttribute("status");
	String hireDate = (String) request.getAttribute("hireDate");
	if (empNo == null) empNo = "";
	if (name == null) name = "";
	if (phone == null) phone = "";
	if (email == null) email = "";
	if (status == null) status = "";
	if (hireDate == null) hireDate = "";
	String msg = request.getParameter("msg");
	String notice = null;
	if ("added".equals(msg)) {
		notice = "HR创建成功，请把工号、初始用户名和初始密码告知HR";
	} else if ("disabled".equals(msg)) {
		notice = "HR账号已禁用";
	} else if ("rehired".equals(msg)) {
		notice = "HR已复职";
	} else if ("updated".equals(msg)) {
		notice = "HR信息修改成功";
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>HR管理 - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card wide">
	<h1>HR管理</h1>
	<% if (error != null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>
	<% if (notice != null) { %>
	<div class="msg ok"><%=(notice)%></div>
	<% } %>

	<form class="search-form" action="<%=ctx%>/hrManagers" method="get">
		<label>工号 <input type="text" name="empNo" value="<%=(empNo)%>" maxlength="10" size="8"></label>
		<label>姓名 <input type="text" name="name" value="<%=(name)%>" maxlength="50" size="8"></label>
		<label>手机 <input type="text" name="phone" value="<%=(phone)%>" maxlength="11" size="10"></label>
		<label>邮箱 <input type="text" name="email" value="<%=(email)%>" maxlength="50" size="14"></label>
		<label>状态
			<select name="status">
				<option value="">全部</option>
				<option value="ACTIVE" <%= "ACTIVE".equals(status) ? "selected" : ""%>>在职</option>
				<option value="LEFT" <%= "LEFT".equals(status) ? "selected" : ""%>>离职</option>
			</select>
		</label>
		<label>入职日期 <input type="date" name="hireDate" value="<%=(hireDate)%>"></label>
		<button type="submit">查 询</button>
		<a class="link" href="<%=ctx%>/hrManagers">重置</a>
		<a class="link" href="<%=ctx%>/hrManagers?action=add">新增HR</a>
	</form>

	<table class="list">
		<thead>
			<tr>
				<th>工号</th>
				<th>姓名</th>
				<th>手机</th>
				<th>员工状态</th>
				<th>账号</th>
				<th>操作</th>
			</tr>
		</thead>
		<tbody>
		<%
		if (hrManagers == null || hrManagers.isEmpty()) {
		%>
			<tr><td colspan="6" class="empty">还没有HR，请点击“新增HR”。</td></tr>
		<%
		} else {
			for (Employee e : hrManagers) {
		%>
			<tr>
				<td><%=(e.getEmployeeNo())%></td>
				<td><%=(e.getName())%></td>
				<td><%=(e.getPhone())%></td>
				<td><%=(e.getStatusLabel())%></td>
				<td>
					<% if (e.hasAccount()) { %>
						<%=(e.getAccountUsername())%>（<%=(e.getAccountStatusLabel())%>）
					<% } else { %>
						未创建账号
					<% } %>
				</td>
				<td class="ops">
					<a class="link" href="<%=ctx%>/employees?action=detail&id=<%=e.getId()%>">查看</a>
					<a class="link" href="<%=ctx%>/hrManagers?action=edit&id=<%=e.getId()%>">修改</a>
					<% if ("LEFT".equals(e.getStatus())) { %>
					<form class="inline-form" action="<%=ctx%>/hrManagers" method="post">
						<input type="hidden" name="action" value="rehire">
						<input type="hidden" name="id" value="<%=e.getId()%>">
						<button type="submit" class="btn-small">复职</button>
					</form>
					<% } else { %>
					<form class="inline-form" action="<%=ctx%>/hrManagers" method="post">
						<input type="hidden" name="action" value="disable">
						<input type="hidden" name="id" value="<%=e.getId()%>">
						<button type="submit" class="btn-danger btn-small">禁用</button>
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
