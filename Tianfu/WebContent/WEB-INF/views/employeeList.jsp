<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="java.util.List,bean.Employee,bean.Department"%>
<%
	String ctx = request.getContextPath();
	List<Employee> employees = (List<Employee>) request.getAttribute("employees");
	List<Department> departments = (List<Department>) request.getAttribute("departments");
	String error = (String) request.getAttribute("error");
	String empNo = (String) request.getAttribute("empNo");
	String name = (String) request.getAttribute("name");
	String phone = (String) request.getAttribute("phone");
	String email = (String) request.getAttribute("email");
	Integer departmentId = (Integer) request.getAttribute("departmentId");
	String role = (String) request.getAttribute("role");
	String status = (String) request.getAttribute("status");
	String hireDate = (String) request.getAttribute("hireDate");
	if (empNo == null) empNo = "";
	if (name == null) name = "";
	if (phone == null) phone = "";
	if (email == null) email = "";
	if (role == null) role = "";
	if (status == null) status = "";
	if (hireDate == null) hireDate = "";
	String pageTitle = (String) request.getAttribute("pageTitle");
	Boolean canAddEmployee = (Boolean) request.getAttribute("canAddEmployee");
	String msg = request.getParameter("msg");
	String notice = null;
	if ("added".equals(msg)) {
		notice = "员工创建成功，请把工号、初始用户名和初始密码告知员工";
	} else if ("updated".equals(msg)) {
		notice = "员工信息修改成功";
	} else if ("disabled".equals(msg)) {
		notice = "员工已办理离职，账号已禁用，档案保留";
	} else if ("rehired".equals(msg)) {
		notice = "员工已复职，账号已恢复";
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title><%=pageTitle%> - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card wide">
	<h1><%=pageTitle%></h1>
	<% if (error != null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>
	<% if (notice != null) { %>
	<div class="msg ok"><%=(notice)%></div>
	<% } %>

	<form class="search-form" action="<%=ctx%>/employees" method="get">
		<label>工号 <input type="text" name="empNo" value="<%=(empNo)%>" maxlength="10" size="8"></label>
		<label>姓名 <input type="text" name="name" value="<%=(name)%>" maxlength="50" size="8"></label>
		<label>手机 <input type="text" name="phone" value="<%=(phone)%>" maxlength="11" size="10"></label>
		<label>邮箱 <input type="text" name="email" value="<%=(email)%>" maxlength="50" size="14"></label>
		<label>部门
			<select name="departmentId">
				<option value="">全部</option>
				<%
				if (departments != null) {
					for (Department d : departments) {
				%>
				<option value="<%=d.getId()%>" <%=departmentId != null && departmentId.intValue() == d.getId() ? "selected" : ""%>><%=(d.getName())%></option>
				<%
					}
				}
				%>
			</select>
		</label>
		<label>角色
			<select name="role">
				<option value="">全部</option>
				<option value="MANAGER" <%= "MANAGER".equals(role) ? "selected" : ""%>>部门经理</option>
				<option value="STAFF" <%= "STAFF".equals(role) ? "selected" : ""%>>普通员工</option>
			</select>
		</label>
		<label>状态
			<select name="status">
				<option value="">全部</option>
				<option value="ACTIVE" <%= "ACTIVE".equals(status) ? "selected" : ""%>>在职</option>
				<option value="LEFT" <%= "LEFT".equals(status) ? "selected" : ""%>>离职</option>
			</select>
		</label>
		<label>入职日期 <input type="date" name="hireDate" value="<%=(hireDate)%>"></label>
		<button type="submit">查 询</button>
		<a class="link" href="<%=ctx%>/employees">重置</a>
		<% if (Boolean.TRUE.equals(canAddEmployee)) { %>
		<a class="link" href="<%=ctx%>/employees?action=add">新增员工</a>
		<% } %>
	</form>

	<table class="list">
		<thead>
			<tr>
				<th>工号</th>
				<th>姓名</th>
				<th>部门</th>
				<th>角色</th>
				<th>员工状态</th>
				<th>账号</th>
				<th>操作</th>
			</tr>
		</thead>
		<tbody>
		<%
		if (employees == null || employees.isEmpty()) {
		%>
			<tr><td colspan="7" class="empty">没有查询到符合条件的员工</td></tr>
		<%
		} else {
			for (Employee e : employees) {
		%>
			<tr>
				<td><%=(e.getEmployeeNo())%></td>
				<td><%=(e.getName())%></td>
				<td><%=(e.getDepartmentName())%></td>
				<td><%=(e.getRoleLabel())%></td>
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
					<% if (e.isEditable()) { %>
						<a class="link" href="<%=ctx%>/employees?action=edit&id=<%=e.getId()%>">修改</a>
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
