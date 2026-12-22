<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="bean.User"%>
<%
	String ctx = request.getContextPath();
	User me = (User) session.getAttribute("user");
	String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>个人资料 - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card">
	<h1>个人资料</h1>
	<% if (error != null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>

	<table class="info">
		<tr><td class="k">用户名</td><td><%=(me.getUsername())%></td></tr>
		<tr><td class="k">姓名</td><td><%=(me.getName())%></td></tr>
		<tr><td class="k">工号</td><td><%=(me.getEmployeeNo())%></td></tr>
		<tr><td class="k">角色</td><td><%=(me.getRoleLabel())%></td></tr>
		<tr><td class="k">部门</td><td><%=(me.getDepartmentName())%></td></tr>
		<tr><td class="k">手机</td><td><%=(me.getPhone())%></td></tr>
		<tr><td class="k">邮箱</td><td><%=(me.getEmail())%></td></tr>
	</table>

	<div class="menu">
		<a href="<%=ctx%>/updateContact">修改联系方式</a>
		<a href="<%=ctx%>/updateUsername">修改用户名</a>
		<a href="<%=ctx%>/updatePassword">修改密码</a>
		<a href="<%=ctx%>/home">返回首页</a>
	</div>
</div>

<%@ include file="footer.jsp"%>

</body>
</html>
