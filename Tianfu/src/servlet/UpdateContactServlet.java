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

@WebServlet("/updateContact")
public class UpdateContactServlet extends BaseServlet {

	private static final long serialVersionUID = 1L;
	private final UserService userService = ServiceRegistry.userService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		forward(req, resp, "updateContact.jsp");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		String phone = param(req, "phone");
		String email = param(req, "email");
		req.setAttribute("formPhone", phone);
		req.setAttribute("formEmail", email);
		try {
			HttpSession session = req.getSession();
			synchronized (session) {
				User updated = userService.updateOwnContact(user, phone, email);
				session.setAttribute("user", updated);
			}
			req.setAttribute("msg", "联系方式修改成功");
			req.setAttribute("msgOk", Boolean.TRUE);
			forward(req, resp, "updateContact.jsp");
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			req.setAttribute("errorField", e.getField());
			forward(req, resp, "updateContact.jsp");
		}
	}
}
