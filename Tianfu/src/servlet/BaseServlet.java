package servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import bean.Employee;
import bean.User;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import service.BusinessException;
import service.UserService;

public abstract class BaseServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	protected User currentUser(HttpServletRequest req) {
		HttpSession session = req.getSession(false);
		return session == null ? null : (User) session.getAttribute("user");
	}

	protected void forward(HttpServletRequest req, HttpServletResponse resp, String view)
			throws ServletException, IOException {
		RequestDispatcher dispatcher = req.getRequestDispatcher("/WEB-INF/views/" + view);
		dispatcher.forward(req, resp);
	}

	protected void redirect(HttpServletRequest req, HttpServletResponse resp, String path)
			throws IOException {
		resp.sendRedirect(req.getContextPath() + path);
	}

	protected void deny(HttpServletRequest req, HttpServletResponse resp, String message)
			throws ServletException, IOException {
		resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
		req.setAttribute("error", message);
		forward(req, resp, "accessDenied.jsp");
	}

	protected String param(HttpServletRequest req, String name) {
		String value = req.getParameter(name);
		return value == null ? "" : value.trim();
	}

	protected Integer intParam(HttpServletRequest req, String name) {
		String value = param(req, name);
		if (value.isEmpty()) {
			return null;
		}
		try {
			return Integer.valueOf(value);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	protected java.math.BigDecimal decimalParam(HttpServletRequest req, String name) {
		String value = param(req, name);
		if (value.isEmpty()) {
			return null;
		}
		try {
			return new java.math.BigDecimal(value);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	protected java.sql.Timestamp tsFromParam(HttpServletRequest req, String name) {
		String value = param(req, name);
		if (value.isEmpty()) {
			return null;
		}
		try {
			return java.sql.Timestamp.valueOf(value + " 00:00:00");
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	protected java.sql.Timestamp tsToParam(HttpServletRequest req, String name) {
		String value = param(req, name);
		if (value.isEmpty()) {
			return null;
		}
		try {
			return java.sql.Timestamp.valueOf(value + " 23:59:59");
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	protected List<Employee> withoutBoss(User user, List<Employee> source) {
		if (user.isBoss()) {
			return source;
		}
		List<Employee> result = new ArrayList<Employee>();
		if (source != null) {
			for (Employee e : source) {
				if (!e.isBoss()) {
					result.add(e);
				}
			}
		}
		return result;
	}

	protected List<Employee> creatorOptionList(User user, UserService userService) {
		try {
			if (user.isBoss() || (user.isManager() && "LOG".equals(user.getDepartmentCode()))) {
				return withoutBoss(user, userService.listAllActiveEmployees());
			}
			if (user.isManager()) {
				return userService.listEmployees(user, "", "", "", "", null, null, "ACTIVE", "");
			}
		} catch (BusinessException ignored) {
		}
		return new ArrayList<Employee>();
	}

	protected List<Employee> deptStaffOptions(User user, UserService userService, String deptCode) {
		try {
			if (user.isManager() && deptCode.equals(user.getDepartmentCode())) {
				return userService.listActiveEmployeesByDepartment(user, user.getDepartmentId());
			}
		} catch (BusinessException ignored) {
		}
		return new ArrayList<Employee>();
	}

	protected List<Employee> logStaffOptions(User user, UserService userService) {
		try {
			if (user.isBoss() || "LOG".equals(user.getDepartmentCode())) {
				return userService.listActiveStaffByDepartmentCode("LOG");
			}
		} catch (BusinessException ignored) {
		}
		return new ArrayList<Employee>();
	}

}
