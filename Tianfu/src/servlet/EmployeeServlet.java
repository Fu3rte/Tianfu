package servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import bean.Department;
import bean.Employee;
import bean.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.BusinessException;
import service.MasterService;
import service.UserService;
import service.ServiceRegistry;
@WebServlet("/employees")
public class EmployeeServlet extends BaseServlet {

	private static final long serialVersionUID = 1L;
	private final UserService userService = ServiceRegistry.userService();
	private final MasterService masterService = ServiceRegistry.masterService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		if (!user.canViewEmployeesPage()) {
			deny(req, resp, "普通员工不能查看员工管理页面");
			return;
		}
		String action = param(req, "action");
		if ("add".equals(action)) {
			if (!user.isHrManager()) {
				deny(req, resp, "只有HR可以新增员工");
				return;
			}
			req.setAttribute("mode", "add");
			Employee form = new Employee();
			form.setRole("STAFF");
			List<Department> depts = businessDepartments();
			if (!depts.isEmpty()) {
				form.setDepartmentId(depts.get(0).getId());
			}
			req.setAttribute("formEmployee", form);
			req.setAttribute("departments", depts);
			forward(req, resp, "employeeForm.jsp");
			return;
		}
		if ("edit".equals(action)) {
			if (!user.isHrManager()) {
				deny(req, resp, "只有HR可以修改员工");
				return;
			}
			Integer id = intParam(req, "id");
			if (id == null) {
				deny(req, resp, "缺少员工编号");
				return;
			}
			try {
				Employee target = userService.findEmployeeDetail(user, id.intValue());
				if (!canEdit(target)) {
					deny(req, resp, "该员工账号由老板管理");
					return;
				}
				req.setAttribute("mode", "edit");
				req.setAttribute("formEmployee", target);
				req.setAttribute("departments", businessDepartments());
				forward(req, resp, "employeeForm.jsp");
			} catch (BusinessException e) {
				req.setAttribute("error", e.getMessage());
				loadList(req, user);
				forward(req, resp, "employeeList.jsp");
			}
			return;
		}
		if ("detail".equals(action)) {
			Integer id = intParam(req, "id");
			if (id == null) {
				deny(req, resp, "缺少员工编号");
				return;
			}
			try {
				Employee target = userService.findEmployeeDetail(user, id.intValue());
				target.setEditable(user.isHrManager() && canEdit(target));
				req.setAttribute("employee", target);
				forward(req, resp, "employeeDetail.jsp");
			} catch (BusinessException e) {
				req.setAttribute("error", e.getMessage());
				loadList(req, user);
				forward(req, resp, "employeeList.jsp");
			}
			return;
		}
		loadList(req, user);
		forward(req, resp, "employeeList.jsp");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		if (!user.isHrManager()) {
			deny(req, resp, "只有HR可以管理员工");
			return;
		}
		String action = param(req, "action");
		try {
			if ("save".equals(action)) {
				String mode = param(req, "mode");
				Employee form = new Employee();
				form.setName(param(req, "name"));
				form.setPhone(param(req, "phone"));
				form.setEmail(param(req, "email"));
				if ("edit".equals(mode)) {
					Integer id = intParam(req, "id");
					String accountUsername = param(req, "accountUsername");
					String newPassword = param(req, "newPassword");
					Integer departmentId = intParam(req, "departmentId");
					String role = param(req, "role");
					form.setId(id == null ? 0 : id.intValue());
					form.setDepartmentId(departmentId == null ? 0 : departmentId.intValue());
					form.setRole(role);
					try {
						if (id == null) {
							throw new BusinessException("缺少员工编号");
						}
						if (departmentId == null) {
							throw new BusinessException("departmentId", "请选择部门");
						}
						if (role.isEmpty()) {
							throw new BusinessException("role", "请选择角色");
						}
						Employee target = userService.findEmployeeDetail(user, id.intValue());
						if (!canEdit(target)) {
							throw new BusinessException("该员工账号由老板管理");
						}
						form.setEmployeeNo(target.getEmployeeNo());
						form.setDepartmentCode(target.getDepartmentCode());
						form.setDepartmentName(target.getDepartmentName());
						form.setStatus(target.getStatus());
						form.setAccountUsername(accountUsername);
						form.setAccountStatus(target.getAccountStatus());
						userService.updateEmployeeWithPassword(user, id.intValue(),
								form.getName(), form.getPhone(), form.getEmail(), accountUsername,
								newPassword, departmentId, role);
						redirect(req, resp, "/employees?msg=updated");
					} catch (BusinessException e) {
						req.setAttribute("error", e.getMessage());
						req.setAttribute("errorField", e.getField());
						req.setAttribute("mode", "edit");
						req.setAttribute("formEmployee", form);
						req.setAttribute("formNewPassword", newPassword);
						req.setAttribute("departments", businessDepartments());
						forward(req, resp, "employeeForm.jsp");
					}
				} else {
					Integer departmentId = intParam(req, "departmentId");
					form.setDepartmentId(departmentId == null ? 0 : departmentId.intValue());
					String role = param(req, "role");
					form.setRole(role);
					String username = param(req, "username");
					req.setAttribute("formUsername", username);
					req.setAttribute("formInitialPassword", param(req, "initialPassword"));
					try {
						if (departmentId == null) {
							throw new BusinessException("departmentId", "请选择部门");
						}
						userService.addEmployee(user, form.getName(), form.getPhone(),
								form.getEmail(), departmentId.intValue(), role, username,
								param(req, "initialPassword"));
						redirect(req, resp, "/employees?msg=added");
					} catch (BusinessException e) {
						req.setAttribute("error", e.getMessage());
						req.setAttribute("errorField", e.getField());
						req.setAttribute("mode", "add");
						req.setAttribute("formEmployee", form);
						req.setAttribute("formUsername", username);
						req.setAttribute("departments", businessDepartments());
						forward(req, resp, "employeeForm.jsp");
					}
				}
				return;
			}
			Integer id = intParam(req, "id");
			if (id == null) {
				throw new BusinessException("缺少员工编号");
			}
			if ("disable".equals(action)) {
				userService.disableEmployee(user, id.intValue());
				redirect(req, resp, "/employees?msg=disabled");
			} else if ("rehire".equals(action)) {
				userService.rehireEmployee(user, id.intValue());
				redirect(req, resp, "/employees?msg=rehired");
			} else {
				throw new BusinessException("不支持的操作");
			}
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			loadList(req, user);
			forward(req, resp, "employeeList.jsp");
		}
	}

	private void loadList(HttpServletRequest req, User user) {
		String empNo = param(req, "empNo");
		String name = param(req, "name");
		String phone = param(req, "phone");
		String email = param(req, "email");
		Integer departmentId = intParam(req, "departmentId");
		String role = param(req, "role");
		String status = param(req, "status");
		String hireDate = param(req, "hireDate");
		req.setAttribute("empNo", empNo);
		req.setAttribute("name", name);
		req.setAttribute("phone", phone);
		req.setAttribute("email", email);
		req.setAttribute("departmentId", departmentId);
		req.setAttribute("role", role);
		req.setAttribute("status", status);
		req.setAttribute("hireDate", hireDate);
		req.setAttribute("pageTitle", user.isHrManager() || user.isBoss() ? "员工管理" : "本部门人员");
		req.setAttribute("canAddEmployee", Boolean.valueOf(user.isHrManager()));
		try {
			List<Employee> employees = userService.listEmployees(user, empNo, name, phone, email,
					departmentId, role, status, hireDate);
			for (Employee employee : employees) {
				employee.setEditable(user.isHrManager() && canEdit(employee));
			}
			req.setAttribute("employees", employees);
			req.setAttribute("departments", masterService.listVisibleDepartments(user));
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			req.setAttribute("employees", new ArrayList<Employee>());
		}
	}

	private List<Department> businessDepartments() throws IOException {
		try {
			List<Department> list = new ArrayList<Department>();
			for (Department d : masterService.listDepartments()) {
				if ("PUR".equals(d.getCode()) || "OPS".equals(d.getCode()) || "LOG".equals(d.getCode())) {
					list.add(d);
				}
			}
			return list;
		} catch (BusinessException e) {
			throw new IOException(e.getMessage());
		}
	}

	private boolean canEdit(Employee target) {
		if (target == null || target.isBoss() || target.isHrManager()) {
			return false;
		}
		return "PUR".equals(target.getDepartmentCode()) || "OPS".equals(target.getDepartmentCode())
				|| "LOG".equals(target.getDepartmentCode());
	}
}
