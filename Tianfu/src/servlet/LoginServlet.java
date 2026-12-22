package servlet;

import java.io.IOException;

import bean.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.BusinessException;
import service.UserService;
import service.ServiceRegistry;

@WebServlet("/login")
public class LoginServlet extends BaseServlet {

	private static final long serialVersionUID = 1L;
	private final UserService userService = ServiceRegistry.userService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		redirect(req, resp, "/index.jsp");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		String username = param(req, "username");
		String password = param(req, "password");
		try {
			User user = userService.login(username, password);
			req.getSession().setAttribute("user", user);
			redirect(req, resp, "/home");
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			req.setAttribute("errorField", e.getField());
			req.setAttribute("username", username);
			req.setAttribute("password", password);
			req.getRequestDispatcher("/index.jsp").forward(req, resp);
		}
	}
}
