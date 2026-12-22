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

@WebServlet("/updatePassword")
public class UpdatePasswordServlet extends BaseServlet {

	private static final long serialVersionUID = 1L;
	private final UserService userService = ServiceRegistry.userService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		forward(req, resp, "updatePassword.jsp");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		String oldPassword = param(req, "oldPassword");
		String newPassword = param(req, "newPassword");
		String confirmPassword = param(req, "confirmPassword");
		try {
			HttpSession session = req.getSession();
			synchronized (session) {
				User updated = userService.updatePassword(user, oldPassword, newPassword, confirmPassword);
				session.setAttribute("user", updated);
			}
			req.setAttribute("msg", "密码修改成功");
			req.setAttribute("msgOk", Boolean.TRUE);
			forward(req, resp, "updatePassword.jsp");
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			req.setAttribute("errorField", e.getField());
			req.setAttribute("formOldPassword", oldPassword);
			req.setAttribute("formNewPassword", newPassword);
			req.setAttribute("formConfirmPassword", confirmPassword);
			forward(req, resp, "updatePassword.jsp");
		}
	}
}
