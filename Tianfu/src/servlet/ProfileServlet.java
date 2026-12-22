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

@WebServlet("/profile")
public class ProfileServlet extends BaseServlet {

	private static final long serialVersionUID = 1L;
	private final UserService userService = ServiceRegistry.userService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		if (user != null) {
			try {
				HttpSession session = req.getSession();
				synchronized (session) {
					User fresh = userService.findLoginUser(user.getId());
					if (fresh != null) {
						session.setAttribute("user", fresh);
					}
				}
			} catch (BusinessException e) {
				req.setAttribute("error", e.getMessage());
			}
		}
		forward(req, resp, "profile.jsp");
	}

}
