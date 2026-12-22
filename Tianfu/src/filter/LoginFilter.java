package filter;

import java.io.IOException;

import bean.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import service.BusinessException;
import service.UserService;
import service.ServiceRegistry;

@WebFilter("/*")
public class LoginFilter implements Filter {

	private final UserService userService = ServiceRegistry.userService();

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest req = (HttpServletRequest) request;
		HttpServletResponse resp = (HttpServletResponse) response;
		req.setCharacterEncoding("UTF-8");
		resp.setCharacterEncoding("UTF-8");
		String path = req.getRequestURI().substring(req.getContextPath().length());

		if (isPublic(path)) {
			chain.doFilter(request, response);
			return;
		}

		HttpSession session = req.getSession(false);
		User user = session == null ? null : (User) session.getAttribute("user");
		if (user == null) {
			resp.sendRedirect(req.getContextPath() + "/index.jsp?msg=illegal");
			return;
		}

		try {
			if (!userService.isActive(user.getEmployeeId())) {
				session.invalidate();
				resp.sendRedirect(req.getContextPath() + "/index.jsp?msg=disabled");
				return;
			}
		} catch (BusinessException e) {
			session.invalidate();
			resp.sendRedirect(req.getContextPath() + "/index.jsp?msg=error");
			return;
		}

		if (path.endsWith(".jsp")) {
			resp.setHeader("Cache-Control", "no-store");
			resp.setDateHeader("Expires", 0);
		}
		chain.doFilter(request, response);
	}

	@Override
	public void destroy() {
	}

	private boolean isPublic(String path) {
		if (path.equals("/") || path.equals("/index.jsp")) {
			return true;
		}
		if (path.equals("/login") || path.equals("/checkUser")) {
			return true;
		}
		if (path.startsWith("/css/") || path.startsWith("/js/")) {
			return true;
		}
		return path.equals("/favicon.ico");
	}
}
