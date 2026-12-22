<%@ page pageEncoding="UTF-8" import="bean.User"%>
<%
	User headerUser = (User) session.getAttribute("user");
	String headerCtx = request.getContextPath();
%>
<div class="topbar">
	<span>
		当前用户：<%=headerUser == null ? "" : (headerUser.getUsername())%>（<%=headerUser == null ? "" : (headerUser.getName())%>）
		<% if (headerUser != null) { %>
			｜<%=(headerUser.getRoleLabel())%>｜<%=(headerUser.getDepartmentName())%>
		<% } %>
	</span>
	<span class="topbar-links">
		<a class="link" href="<%=headerCtx%>/home">首页</a>
		<a class="link" href="<%=headerCtx%>/profile">个人资料</a>
		<a class="link" href="<%=headerCtx%>/logout">退出登录</a>
	</span>
</div>
