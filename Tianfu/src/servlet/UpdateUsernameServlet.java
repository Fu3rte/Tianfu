package servlet;

import java.io.IOException;

import bean.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import service.BusinessException;
import service.UserService;
import service.ServiceRegistry;

@WebServlet("/updateUsername")
public class UpdateUsernameServlet extends BaseServlet {

	private static final long serialVersionUID = 1L;
	private final UserService userService = ServiceRegistry.userService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		forward(req, resp, "updateUsername.jsp");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		String newUsername = param(req, "username");
		req.setAttribute("newUsername", newUsername);
		try {
			HttpSession session = req.getSession();
			synchronized (session) {
				User updated = userService.updateUsername(user, newUsername);
				session.setAttribute("user", updated);
			}
			req.setAttribute("msg", "用户名修改成功");
			req.setAttribute("msgOk", Boolean.TRUE);
			forward(req, resp, "updateUsername.jsp");
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			req.setAttribute("errorField", e.getField());
			forward(req, resp, "updateUsername.jsp");
		}
	}
}
