package servlet;

import java.io.IOException;
import java.util.List;

import bean.Employee;
import bean.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.BusinessException;
import service.UserService;
import service.ServiceRegistry;

@WebServlet("/hrManagers")
public class HrManagerServlet extends BaseServlet {

	private static final long serialVersionUID = 1L;
	private final UserService userService = ServiceRegistry.userService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		if (!user.isBoss()) {
			deny(req, resp, "只有老板可以管理HR");
			return;
		}
		String action = param(req, "action");
		if ("add".equals(action)) {
			forward(req, resp, "hrManagerForm.jsp");
			return;
		}
		if ("edit".equals(action)) {
			Integer id = intParam(req, "id");
			if (id == null) {
				deny(req, resp, "缺少员工编号");
				return;
			}
			try {
				Employee target = userService.findEmployeeDetail(user, id.intValue());
				if (!target.isHrManager()) {
					deny(req, resp, "只能修改HR");
					return;
				}
				req.setAttribute("formEmployee", target);
				forward(req, resp, "hrManagerEditForm.jsp");
			} catch (BusinessException e) {
				req.setAttribute("error", e.getMessage());
				loadList(req, user);
				forward(req, resp, "hrManagerList.jsp");
			}
			return;
		}
		loadList(req, user);
		forward(req, resp, "hrManagerList.jsp");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		if (!user.isBoss()) {
			deny(req, resp, "只有老板可以管理HR");
			return;
		}
		String action = param(req, "action");
		try {
			if ("save".equals(action)) {
				String name = param(req, "name");
				String phone = param(req, "phone");
				String email = param(req, "email");
				String username = param(req, "username");
				String initialPassword = param(req, "initialPassword");
				req.setAttribute("formName", name);
				req.setAttribute("formPhone", phone);
				req.setAttribute("formEmail", email);
				req.setAttribute("formUsername", username);
				req.setAttribute("formInitialPassword", initialPassword);
				try {
					userService.addHrManager(user, name, phone, email, username, initialPassword);
					redirect(req, resp, "/hrManagers?msg=added");
				} catch (BusinessException e) {
					req.setAttribute("error", e.getMessage());
					req.setAttribute("errorField", e.getField());
					forward(req, resp, "hrManagerForm.jsp");
				}
				return;
			}
			Integer id = intParam(req, "id");
			if (id == null) {
				throw new BusinessException("缺少员工编号");
			}
			if ("update".equals(action)) {
				String name = param(req, "name");
				String phone = param(req, "phone");
				String email = param(req, "email");
				String accountUsername = param(req, "accountUsername");
				String newPassword = param(req, "newPassword");
				try {
					Employee target = userService.findEmployeeDetail(user, id.intValue());
					if (!target.isHrManager()) {
						throw new BusinessException("只能修改HR");
					}
					userService.updateEmployeeWithPassword(user, id.intValue(),
							name, phone, email, accountUsername, newPassword, null, null);
					redirect(req, resp, "/hrManagers?msg=updated");
				} catch (BusinessException e) {
					req.setAttribute("error", e.getMessage());
					req.setAttribute("errorField", e.getField());
					Employee target = userService.findEmployeeDetail(user, id.intValue());
					target.setName(name);
					target.setPhone(phone);
					target.setEmail(email);
					target.setAccountUsername(accountUsername);
					req.setAttribute("formEmployee", target);
					req.setAttribute("formNewPassword", newPassword);
					forward(req, resp, "hrManagerEditForm.jsp");
				}
				return;
			}
			if ("disable".equals(action)) {
				userService.disableEmployee(user, id.intValue());
				redirect(req, resp, "/hrManagers?msg=disabled");
			} else if ("rehire".equals(action)) {
				userService.rehireEmployee(user, id.intValue());
				redirect(req, resp, "/hrManagers?msg=rehired");
			} else {
				throw new BusinessException("不支持的操作");
			}
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			loadList(req, user);
			forward(req, resp, "hrManagerList.jsp");
		}
	}

	private void loadList(HttpServletRequest req, User user) {
		String empNo = param(req, "empNo");
		String name = param(req, "name");
		String phone = param(req, "phone");
		String email = param(req, "email");
		String status = param(req, "status");
		String hireDate = param(req, "hireDate");
		req.setAttribute("empNo", empNo);
		req.setAttribute("name", name);
		req.setAttribute("phone", phone);
		req.setAttribute("email", email);
		req.setAttribute("status", status);
		req.setAttribute("hireDate", hireDate);
		try {
			List<Employee> list = userService.listHrManagers(empNo, name, phone, email, status, hireDate);
			req.setAttribute("hrManagers", list);
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
		}
	}
}
