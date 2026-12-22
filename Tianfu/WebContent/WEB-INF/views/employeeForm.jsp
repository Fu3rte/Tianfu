<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
	import="java.util.List,bean.Employee,bean.Department"%>
<%
	String ctx = request.getContextPath();
	String error = (String) request.getAttribute("error");
	String errorField = (String) request.getAttribute("errorField");
	String formInitialPassword = (String) request.getAttribute("formInitialPassword");
	String formNewPassword = (String) request.getAttribute("formNewPassword");
	if (formInitialPassword == null) formInitialPassword = "";
	if (formNewPassword == null) formNewPassword = "";
	String mode = (String) request.getAttribute("mode");
	String formUsername = (String) request.getAttribute("formUsername");
	Employee form = (Employee) request.getAttribute("formEmployee");
	List<Department> departments = (List<Department>) request.getAttribute("departments");
	if (formUsername == null) {
		formUsername = "";
	}
	if (form == null) {
		form = new Employee();
	}
	boolean edit = "edit".equals(mode);
	if (mode == null) {
		mode = "add";
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title><%=edit ? "修改员工" : "新增员工"%> - 天福企业管理系统</title>
<link rel="stylesheet" href="<%=ctx%>/css/style.css">
<script src="<%=ctx%>/js/check.js?v=5"></script>
</head>
<body>

<%@ include file="header.jsp"%>

<div class="card">
	<h1><%=edit ? "修改员工" : "新增员工"%></h1>
	<% if (error != null && errorField == null) { %>
	<div class="msg error"><%=(error)%></div>
	<% } %>

	<form action="<%=ctx%>/employees" method="post" onsubmit="return checkEmployeeForm()">
		<input type="hidden" name="action" value="save">
		<input type="hidden" name="mode" value="<%=mode%>">
		<% if (edit) { %>
		<input type="hidden" name="id" value="<%=form.getId()%>">
		<% } %>

		<% if (edit) { %>
		<div class="row">
			<label>工号</label>
			<div class="readonly"><%=(form.getEmployeeNo())%></div>
		</div>
		<% } else { %>
		<div class="row">
			<label>工号</label>
			<div class="readonly">保存后由系统自动生成</div>
		</div>
		<% } %>
		<div class="row">
			<label for="name">姓名</label>
			<input type="text" id="name" name="name" value="<%=form.getName() == null ? "" : form.getName()%>" maxlength="50"
				onblur="checkNameField('name', 'tipName')">
			<span class="tip" id="tipName"><%= "name".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="phone">手机</label>
			<input type="text" id="phone" name="phone" value="<%=form.getPhone() == null ? "" : form.getPhone()%>" maxlength="11"
				onblur="checkPhoneField('phone', 'tipPhone')">
			<span class="tip" id="tipPhone"><%= "phone".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="email">邮箱</label>
			<input type="text" id="email" name="email" value="<%=form.getEmail() == null ? "" : form.getEmail()%>" maxlength="50"
				onblur="checkEmailField('email', 'tipEmail')">
			<span class="tip" id="tipEmail"><%= "email".equals(errorField) ? (error) : "" %></span>
		</div>

		<% if (edit) { %>
		<div class="row">
			<label for="departmentId">部门</label>
			<select id="departmentId" name="departmentId">
				<%
				if (departments != null) {
					for (Department d : departments) {
				%>
				<option value="<%=d.getId()%>" <%=form.getDepartmentId() == d.getId() ? "selected" : ""%>><%=(d.getName())%></option>
				<%
					}
				}
				%>
			</select>
			<span class="tip" id="tipDepartmentId"><%= "departmentId".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="role">角色</label>
			<select id="role" name="role">
				<option value="STAFF" <%= "STAFF".equals(form.getRole()) ? "selected" : ""%>>普通员工</option>
				<option value="MANAGER" <%= "MANAGER".equals(form.getRole()) ? "selected" : ""%>>部门经理</option>
			</select>
			<span class="tip" id="tipRole"><%= "role".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="username">登录账号</label>
			<% if (form.hasAccount()) { %>
			<input type="hidden" id="usernameExclude" value="<%=form.getId()%>">
			<input type="text" id="username" name="accountUsername" value="<%=(form.getAccountUsername())%>" maxlength="30"
				onblur="checkUsernameExists()">
			<span class="tip" id="tipUsername"><%= "username".equals(errorField) ? (error) : "" %></span>
			<% } else { %>
			<div class="readonly">未创建账号</div>
			<% } %>
		</div>
		<div class="row">
			<label for="newPassword">重置登录密码</label>
			<input type="password" id="newPassword" name="newPassword" value="<%=formNewPassword%>" maxlength="50"
				onblur="checkOptionalPasswordField('newPassword', 'tipNewPassword')">
			<span class="tip" id="tipNewPassword"><%= "newPassword".equals(errorField) ? (error) : "留空表示不修改"%></span>
		</div>
		<% } else { %>
		<div class="row">
			<label for="departmentId">部门</label>
			<select id="departmentId" name="departmentId">
				<%
				if (departments != null) {
					for (Department d : departments) {
				%>
				<option value="<%=d.getId()%>" <%=form.getDepartmentId() == d.getId() ? "selected" : ""%>><%=(d.getName())%></option>
				<%
					}
				}
				%>
			</select>
			<span class="tip" id="tipDepartmentId"><%= "departmentId".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="role">角色</label>
			<select id="role" name="role">
				<option value="STAFF" <%= "STAFF".equals(form.getRole()) ? "selected" : ""%>>普通员工</option>
				<option value="MANAGER" <%= "MANAGER".equals(form.getRole()) ? "selected" : ""%>>部门经理</option>
			</select>
			<span class="tip" id="tipRole"><%= "role".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="username">初始用户名</label>
			<input type="text" id="username" name="username" value="<%=(formUsername)%>" maxlength="30"
				onblur="checkUsernameExists()">
			<span class="tip" id="tipUsername"><%= "username".equals(errorField) ? (error) : "" %></span>
		</div>
		<div class="row">
			<label for="initialPassword">初始密码</label>
			<input type="password" id="initialPassword" name="initialPassword" value="<%=formInitialPassword%>" maxlength="50"
				onblur="checkPasswordField('initialPassword', 'tipInitialPassword')">
			<span class="tip" id="tipInitialPassword"><%= "initialPassword".equals(errorField) ? (error) : "" %></span>
		</div>
		<% } %>

		<div class="row actions">
			<button type="submit">保 存</button>
			<a class="link" href="<%=ctx%>/employees">返回列表</a>
		</div>
	</form>
</div>

<%@ include file="footer.jsp"%>

</body>
</html>
