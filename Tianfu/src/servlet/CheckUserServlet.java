package servlet;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.BusinessException;
import service.UserService;
import service.ServiceRegistry;

@WebServlet("/checkUser")
public class CheckUserServlet extends BaseServlet {

	private static final long serialVersionUID = 1L;
	private final UserService userService = ServiceRegistry.userService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		resp.setContentType("text/plain;charset=UTF-8");
		String username = param(req, "username");
		Integer exclude = intParam(req, "exclude");
		try {
			boolean exists;
			if (exclude != null && exclude.intValue() > 0) {
				exists = userService.usernameExistsExcept(username, exclude.intValue());
			} else {
				exists = userService.usernameExists(username);
			}
			resp.getWriter().write(exists ? "1" : "0");
		} catch (BusinessException e) {
			resp.getWriter().write("0");
		}
	}
}
