package service;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import bean.Department;
import bean.Employee;
import bean.EmploymentHistory;
import bean.User;
import dao.MasterDao;
import dao.UserDao;
import util.DBUtility;

public class UserService {

	private static final Object EMP_NO_LOCK = new Object();
	private static final ConcurrentHashMap<Integer, ReentrantLock> employeeLocks = new ConcurrentHashMap<Integer, ReentrantLock>();
	private final UserDao userDao = new UserDao();
	private final MasterDao masterDao = new MasterDao();

	UserService() {
	}

	private ReentrantLock employeeLock(int employeeId) {
		return employeeLocks.computeIfAbsent(Integer.valueOf(employeeId), key -> new ReentrantLock());
	}

	public User login(String username, String password) throws BusinessException {
		if (username == null || username.trim().isEmpty()) {
			throw new BusinessException("username", "用户名不能为空");
		}
		if (password == null || password.isEmpty()) {
			throw new BusinessException("password", "密码不能为空");
		}
		validateUsernameField(username.trim());
		try {
			validatePassword(password);
		} catch (BusinessException e) {
			throw new BusinessException("password", e.getMessage());
		}
		try {
			User user = userDao.findLoginByUsername(username.trim());
			if (user == null) {
				throw new BusinessException("username", "用户名不存在");
			}
			if ("LEFT".equals(user.getEmployeeStatus())) {
				throw new BusinessException("该员工已离职，账号已停用");
			}
			if ("DISABLED".equals(user.getAccountStatus())) {
				throw new BusinessException("账号已停用，请联系HR");
			}

			if (!password.equals(user.getPassword())) {
				throw new BusinessException("password", "密码错误");
			}
			return user;
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public boolean isActive(int employeeId) throws BusinessException {
		try {
			return userDao.isActive(employeeId);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public boolean usernameExists(String username) throws BusinessException {
		try {
			return userDao.usernameExists(username);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public boolean usernameExistsExcept(String username, int employeeId) throws BusinessException {
		try {
			return userDao.usernameExistsExcept(username, employeeId);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public int addHrManager(User operator, String name, String phone, String email, String username,
			String initialPassword) throws BusinessException {
		if (!operator.isBoss()) {
			throw new BusinessException("只有老板可以创建HR");
		}
		validateBasicFields(name, phone, email);
		validateUsernameField(username);
		validateInitialPassword(initialPassword);
		try {
			Department department = masterDao.findDepartmentByCode("HR");
			if (department == null) {
				throw new BusinessException("人力资源部不存在");
			}
			return insertNewEmployee(operator, name, phone, email, department, "MANAGER", username,
					initialPassword, "老板创建HR并发放初始账号", "新增HR失败，请稍后重试");
		} catch (SQLException e) {
			throw new BusinessException("新增HR失败，请稍后重试");
		}
	}

	public int addEmployee(User operator, String name, String phone, String email,
			int departmentId, String role, String username, String initialPassword) throws BusinessException {
		if (!operator.isHrManager()) {
			throw new BusinessException("只有HR可以新增员工");
		}
		validateBasicFields(name, phone, email);
		validateUsernameField(username);
		validateInitialPassword(initialPassword);
		if (!"MANAGER".equals(role) && !"STAFF".equals(role)) {
			throw new BusinessException("role", "角色只能是部门经理或普通员工");
		}
		try {
			Department department = masterDao.findDepartmentById(departmentId);
			if (department == null) {
				throw new BusinessException("departmentId", "部门不存在");
			}
			if (!"PUR".equals(department.getCode()) && !"OPS".equals(department.getCode())
					&& !"LOG".equals(department.getCode())) {
				throw new BusinessException("departmentId", "HR只能创建采购、运营、仓储部门员工");
			}
			return insertNewEmployee(operator, name, phone, email, department, role, username,
					initialPassword, "HR建档并发放初始账号", "新增员工失败，请稍后重试");
		} catch (SQLException e) {
			throw new BusinessException("新增员工失败，请稍后重试");
		}
	}

	private int insertNewEmployee(User operator, String name, String phone, String email,
			Department department, String role, String username, String initialPassword,
			String historyRemark, String failMessage) throws BusinessException {
		synchronized (EMP_NO_LOCK) {
			Connection con = null;
			try {
				con = DBUtility.getConnection();
				con.setAutoCommit(false);
				if (userDao.usernameExists(con, username.trim())) {
					throw new BusinessException("username", "用户名重复，请换一个");
				}
				Employee e = new Employee();
				e.setEmployeeNo(userDao.nextEmployeeNo(con));
				e.setName(name.trim());
				e.setPhone(phone.trim());
				e.setEmail(email.trim());
				e.setDepartmentId(department.getId());
				e.setRole(role);
				e.setStatus("ACTIVE");
				e.setHireDate(new Date(System.currentTimeMillis()));
				e.setCreatedBy(operator.getEmployeeId());
				int employeeId = userDao.insertEmployee(con, e);
				userDao.insertAccount(con, employeeId, username.trim(), initialPassword, "ACTIVE");
				EmploymentHistory h = buildHistory(employeeId, "HIRE", e.getDepartmentId(),
						operator.getEmployeeId(), historyRemark);
				userDao.insertHistory(con, h);
				con.commit();
				return employeeId;
			} catch (SQLException ex) {
				if (con != null) {
					try {
						con.rollback();
					} catch (SQLException ignored) {
					}
				}
				throw new BusinessException(failMessage);
			} catch (BusinessException ex) {
				if (con != null) {
					try {
						con.rollback();
					} catch (SQLException ignored) {
					}
				}
				throw ex;
			} finally {
				if (con != null) {
					try {
						con.close();
					} catch (SQLException ignored) {
					}
				}
			}
		}
	}

	public List<Employee> listEmployees(User operator, String empNo, String name, String phone,
			String email, Integer departmentId, String role, String status, String hireDate)
			throws BusinessException {
		try {
			if (operator.isBoss() || operator.isHrManager()) {
				return userDao.listEmployees(empNo, name, phone, email, departmentId, role, status,
						hireDate, null, null, false);
			}
			if (operator.isManager()) {
				return userDao.listEmployees(empNo, name, phone, email, null, role, status, hireDate,
						operator.getDepartmentId(), null, false);
			}
			return userDao.listEmployees(empNo, name, phone, email, null, role, status, hireDate, null,
					operator.getEmployeeId(), false);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public List<Employee> listHrManagers(String empNo, String name, String phone, String email,
			String status, String hireDate) throws BusinessException {
		try {
			return userDao.listHrManagers(empNo, name, phone, email, status, hireDate);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public Employee findEmployeeById(int employeeId) throws BusinessException {
		try {
			Employee e = userDao.findEmployeeById(employeeId);
			if (e == null) {
				throw new BusinessException("员工不存在");
			}
			return e;
		} catch (SQLException ex) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public Employee findEmployeeDetail(User operator, int employeeId) throws BusinessException {
		try {
			Employee target = userDao.findEmployeeById(employeeId);
			if (target == null) {
				throw new BusinessException("员工不存在");
			}
			if (target.isBoss() && !operator.isBoss()) {
				throw new BusinessException("员工不存在");
			}
			if (operator.isBoss() || operator.isHrManager()) {
				// 可以查看
			} else if (operator.isManager()) {
				if (target.getDepartmentId() != operator.getDepartmentId()) {
					throw new BusinessException("只能查看本部门员工");
				}
			} else if (target.getId() != operator.getEmployeeId()) {
				throw new BusinessException("只能查看本人信息");
			}
			target.setHistory(userDao.listHistory(employeeId));
			if (!operator.isBoss()) {
				Integer bossId = userDao.findBossId();
				if (bossId != null && target.getHistory() != null) {
					for (EmploymentHistory history : target.getHistory()) {
						if (history.getOperatorId() != null
								&& history.getOperatorId().intValue() == bossId.intValue()) {
							history.setOperatorName("系统");
						}
					}
				}
			}
			return target;
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public List<Employee> listActiveStaffByDepartmentCode(String deptCode) throws BusinessException {
		try {
			return userDao.listActiveStaffByDepartmentCode(deptCode);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public List<Employee> listAllActiveEmployees() throws BusinessException {
		try {
			return userDao.listAllActiveEmployees();
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public List<Employee> listActiveEmployeesByDepartment(User operator, int departmentId) throws BusinessException {
		if (!operator.isBoss() && !operator.isHrManager() && operator.getDepartmentId() != departmentId) {
			throw new BusinessException("无权查看该部门员工");
		}
		try {
			return userDao.listActiveEmployeesByDepartment(departmentId);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public void updateEmployeeWithPassword(User operator, int employeeId, String name, String phone,
			String email, String newUsername, String newPassword, Integer departmentId, String role)
			throws BusinessException {
		ReentrantLock lock = employeeLock(employeeId);
		lock.lock();
		try {
			Employee target = getUserForManage(operator, employeeId);
			validateBasicFields(name, phone, email);
			Department newDepartment = null;
			String newRole = null;
			boolean deptRoleChanged = false;
			if (departmentId != null || (role != null && !role.trim().isEmpty())) {
				if (!operator.isHrManager()) {
					throw new BusinessException("只有HR可以调整部门或角色");
				}
				if (departmentId == null) {
					throw new BusinessException("departmentId", "请选择部门");
				}
				newDepartment = masterDao.findDepartmentById(departmentId.intValue());
				if (newDepartment == null) {
					throw new BusinessException("departmentId", "部门不存在");
				}
				if (!"PUR".equals(newDepartment.getCode()) && !"OPS".equals(newDepartment.getCode())
						&& !"LOG".equals(newDepartment.getCode())) {
					throw new BusinessException("departmentId", "只能调整到采购、运营、仓储部门");
				}
				newRole = role == null ? "" : role.trim();
				if (!"MANAGER".equals(newRole) && !"STAFF".equals(newRole)) {
					throw new BusinessException("role", "角色只能是部门经理或普通员工");
				}
				deptRoleChanged = newDepartment.getId() != target.getDepartmentId()
						|| !newRole.equals(target.getRole());
			}
			String usernameToSet = null;
			if (newUsername != null && !newUsername.trim().isEmpty()) {
				String trimmedUsername = newUsername.trim();
				if (!trimmedUsername.equals(target.getAccountUsername())) {
					if (!target.hasAccount()) {
						throw new BusinessException("该员工尚未创建登录账号");
					}
					try {
						validateUsername(trimmedUsername);
					} catch (BusinessException e) {
						throw new BusinessException("username", e.getMessage());
					}
					usernameToSet = trimmedUsername;
				}
			}
			if (newPassword != null && !newPassword.isEmpty()) {
				if (!target.hasAccount()) {
					throw new BusinessException("该员工尚未创建登录账号");
				}
				try {
					validatePassword(newPassword);
				} catch (BusinessException e) {
					throw new BusinessException("newPassword", e.getMessage());
				}
			}
			Connection con = DBUtility.getConnection();
			try {
				con.setAutoCommit(false);
				if (usernameToSet != null) {
					if (userDao.usernameExistsExcept(con, usernameToSet, employeeId)) {
						throw new BusinessException("username", "用户名重复，请换一个");
					}
					userDao.updateAccountUsername(con, employeeId, usernameToSet);
				}
				target.setName(name.trim());
				target.setPhone(phone.trim());
				target.setEmail(email.trim());
				userDao.updateEmployeeBasic(con, target);
				if (deptRoleChanged) {
					target.setDepartmentId(newDepartment.getId());
					target.setRole(newRole);
					userDao.updateEmployeeDepartmentRole(con, employeeId, newDepartment.getId(), newRole);
					EmploymentHistory th = buildHistory(employeeId, "TRANSFER", newDepartment.getId(),
							operator.getEmployeeId(), "调整部门/角色：" + newDepartment.getName() + " / "
									+ ("MANAGER".equals(newRole) ? "部门经理" : "普通员工"));
					userDao.insertHistory(con, th);
				}
				if (newPassword != null && !newPassword.isEmpty()) {
					userDao.updateAccountPassword(con, employeeId, newPassword);
					EmploymentHistory h = buildHistory(employeeId, "RESET", target.getDepartmentId(),
							operator.getEmployeeId(), "重置登录密码");
					userDao.insertHistory(con, h);
				}
				con.commit();
			} catch (SQLException ex) {
				con.rollback();
				throw ex;
			} catch (BusinessException ex) {
				con.rollback();
				throw ex;
			} finally {
				con.close();
			}
		} catch (SQLException e) {
			throw new BusinessException("修改员工信息失败，请稍后重试");
		} finally {
			lock.unlock();
		}
	}

	public void disableEmployee(User operator, int employeeId) throws BusinessException {
		ReentrantLock lock = employeeLock(employeeId);
		lock.lock();
		try {
		Employee target = getUserForManage(operator, employeeId);
		if ("LEFT".equals(target.getStatus())) {
			throw new BusinessException("该员工已经是离职状态");
		}
		try {
			Connection con = DBUtility.getConnection();
			try {
				con.setAutoCommit(false);
				userDao.updateEmployeeStatus(con, target.getId(), "LEFT",
						new Date(System.currentTimeMillis()));
				userDao.updateAccountStatus(con, target.getId(), "DISABLED");
				EmploymentHistory h = buildHistory(target.getId(), "LEAVE", target.getDepartmentId(),
						operator.getEmployeeId(), "办理离职，账号禁用但不删除");
				userDao.insertHistory(con, h);
				con.commit();
			} catch (SQLException ex) {
				con.rollback();
				throw ex;
			} finally {
				con.close();
			}
		} catch (SQLException e) {
			throw new BusinessException("办理离职失败，请稍后重试");
		}
		} finally {
			lock.unlock();
		}
	}

	public void rehireEmployee(User operator, int employeeId) throws BusinessException {
		ReentrantLock lock = employeeLock(employeeId);
		lock.lock();
		try {
		Employee target = getUserForManage(operator, employeeId);
		if (!"LEFT".equals(target.getStatus())) {
			throw new BusinessException("只有离职员工可以复职");
		}
		if (!target.hasAccount()) {
			throw new BusinessException("该员工尚未创建账号，不能复职");
		}
		try {
			Connection con = DBUtility.getConnection();
			try {
				con.setAutoCommit(false);
				userDao.updateEmployeeStatus(con, target.getId(), "ACTIVE", null);
				userDao.updateAccountStatus(con, target.getId(), "ACTIVE");
				EmploymentHistory h = buildHistory(target.getId(), "REHIRE", target.getDepartmentId(),
						operator.getEmployeeId(), "复职，账号恢复");
				userDao.insertHistory(con, h);
				con.commit();
			} catch (SQLException ex) {
				con.rollback();
				throw ex;
			} finally {
				con.close();
			}
		} catch (SQLException e) {
			throw new BusinessException("复职失败，请稍后重试");
		}
		} finally {
			lock.unlock();
		}
	}



	public User findLoginUser(int accountId) throws BusinessException {
		try {
			return userDao.findLoginByAccountId(accountId);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	private User reloadLoginUser(User loginUser) throws BusinessException {
		try {
			User fresh = userDao.findLoginByAccountId(loginUser.getId());
			return fresh != null ? fresh : loginUser;
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public User updateOwnContact(User loginUser, String phone, String email) throws BusinessException {
		validateContactFields(phone, email);
		ReentrantLock lock = employeeLock(loginUser.getEmployeeId());
		lock.lock();
		try {
			try {
				Connection con = DBUtility.getConnection();
				try {
					con.setAutoCommit(false);
					userDao.updateOwnContact(con, loginUser.getEmployeeId(), phone.trim(), email.trim());
					con.commit();
				} catch (SQLException ex) {
					con.rollback();
					throw ex;
				} finally {
					con.close();
				}
				return reloadLoginUser(loginUser);
			} catch (SQLException e) {
				throw new BusinessException("修改联系方式失败，请稍后重试");
			}
		} finally {
			lock.unlock();
		}
	}

	public User updateUsername(User loginUser, String newUsername) throws BusinessException {
		newUsername = newUsername == null ? "" : newUsername.trim();
		validateUsernameField(newUsername);
		if (newUsername.equals(loginUser.getUsername())) {
			throw new BusinessException("username", "新用户名和原用户名相同");
		}
		ReentrantLock lock = employeeLock(loginUser.getEmployeeId());
		lock.lock();
		try {
			try {
				Connection con = DBUtility.getConnection();
				try {
					con.setAutoCommit(false);
					if (userDao.usernameExistsExcept(con, newUsername, loginUser.getEmployeeId())) {
						throw new BusinessException("username", "用户名重复，请换一个");
					}
					userDao.updateAccountUsername(con, loginUser.getEmployeeId(), newUsername);
					con.commit();
				} catch (SQLException ex) {
					con.rollback();
					throw ex;
				} catch (BusinessException ex) {
					con.rollback();
					throw ex;
				} finally {
					con.close();
				}
				return reloadLoginUser(loginUser);
			} catch (SQLException e) {
				throw new BusinessException("修改用户名失败，请稍后重试");
			}
		} finally {
			lock.unlock();
		}
	}

	public User updatePassword(User loginUser, String oldPassword, String newPassword,
			String confirmPassword) throws BusinessException {
		if (isBlank(oldPassword)) {
			throw new BusinessException("oldPassword", "请输入原密码");
		}
		try {
			validatePassword(newPassword);
		} catch (BusinessException e) {
			throw new BusinessException("newPassword", e.getMessage());
		}
		if (newPassword.equals(oldPassword)) {
			throw new BusinessException("newPassword", "新密码不能和原密码相同");
		}
		if (!newPassword.equals(confirmPassword)) {
			throw new BusinessException("confirmPassword", "两次输入的新密码不一致");
		}
		ReentrantLock lock = employeeLock(loginUser.getEmployeeId());
		lock.lock();
		try {
			try {
				User dbUser = userDao.findLoginByAccountId(loginUser.getId());
				if (dbUser == null) {
					throw new BusinessException("账号不存在，请重新登录");
				}
				if (!dbUser.getPassword().equals(oldPassword)) {
					throw new BusinessException("oldPassword", "原密码错误");
				}
				Connection con = DBUtility.getConnection();
				try {
					con.setAutoCommit(false);
					userDao.updateAccountPassword(con, loginUser.getEmployeeId(), newPassword);
					con.commit();
				} catch (SQLException ex) {
					con.rollback();
					throw ex;
				} finally {
					con.close();
				}
				return reloadLoginUser(loginUser);
			} catch (SQLException e) {
				throw new BusinessException("修改密码失败，请稍后重试");
			}
		} finally {
			lock.unlock();
		}
	}

	public void validateUsername(String username) throws BusinessException {
		if (isBlank(username)) {
			throw new BusinessException("用户名不能为空");
		}
		String error = "用户名必须至少8位，含2字母2数字及大小写";
		username = username.trim();
		if (username.length() < 8 || username.length() > 30) {
			throw new BusinessException(error);
		}
		for (int i = 0; i < username.length(); i++) {
			char c = username.charAt(i);
			if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9'))) {
				throw new BusinessException(error);
			}
		}
		if (countLetter(username) < 2 || countDigit(username) < 2 || !hasUpper(username) || !hasLower(username)) {
			throw new BusinessException(error);
		}
	}

	public void validatePassword(String password) throws BusinessException {
		if (password == null || password.isEmpty()) {
			throw new BusinessException("密码不能为空");
		}
		String error = "密码必须至少8位，含2字母2数字及大小写";
		if (password.length() < 8 || password.length() > 50 || hasWhitespace(password)
				|| countLetter(password) < 2 || countDigit(password) < 2 || !hasUpper(password) || !hasLower(password)) {
			throw new BusinessException(error);
		}
	}

	private boolean hasWhitespace(String text) {
		for (int i = 0; i < text.length(); i++) {
			if (Character.isWhitespace(text.charAt(i))) {
				return true;
			}
		}
		return false;
	}

	private void validateBasicFields(String name, String phone, String email) throws BusinessException {
		if (isBlank(name) || !isNameOk(name.trim())) {
			throw new BusinessException("name", "姓名只能是汉字或字母");
		}
		if (name.trim().length() > 50) {
			throw new BusinessException("name", "姓名不能超过50个字符");
		}
		validateContactFields(phone, email);
	}

	private void validateContactFields(String phone, String email) throws BusinessException {
		if (isBlank(phone) || !phone.trim().matches("[0-9]{11}")) {
			throw new BusinessException("phone", "手机号必须是11位数字");
		}
		if (isBlank(email) || !email.trim().matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")) {
			throw new BusinessException("email", "邮箱格式不正确");
		}
		if (email.trim().length() > 50) {
			throw new BusinessException("email", "邮箱不能超过50个字符");
		}
	}

	private void validateInitialPassword(String initialPassword) throws BusinessException {
		try {
			validatePassword(initialPassword);
		} catch (BusinessException e) {
			throw new BusinessException("initialPassword", e.getMessage());
		}
	}

	private void validateUsernameField(String username) throws BusinessException {
		try {
			validateUsername(username);
		} catch (BusinessException e) {
			throw new BusinessException("username", e.getMessage());
		}
	}

	private Employee getUserForManage(User operator, int employeeId) throws BusinessException {
		Employee target = null;
		try {
			target = userDao.findEmployeeById(employeeId);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
		if (target == null) {
			throw new BusinessException("员工不存在");
		}
		if (target.isBoss()) {
			throw new BusinessException("老板账号不能被操作");
		}
		if (target.isHrManager()) {
			if (!operator.isBoss()) {
				throw new BusinessException("只有老板可以管理HR");
			}
		} else {
			if (operator.isBoss()) {
				throw new BusinessException("老板只负责创建和管理HR");
			}
			if (!operator.isHrManager()) {
				throw new BusinessException("只有HR可以管理员工");
			}
			if (!"PUR".equals(target.getDepartmentCode()) && !"OPS".equals(target.getDepartmentCode())
					&& !"LOG".equals(target.getDepartmentCode())) {
				throw new BusinessException("HR不能操作该部门员工");
			}
		}
		return target;
	}

	private EmploymentHistory buildHistory(int employeeId, String eventType, Integer departmentId,
			Integer operatorId, String remark) {
		EmploymentHistory h = new EmploymentHistory();
		h.setEmployeeId(employeeId);
		h.setEventType(eventType);
		h.setDepartmentId(departmentId);
		h.setOperatorId(operatorId);
		h.setRemark(remark);
		return h;
	}

	private boolean isNameOk(String name) {
		for (int i = 0; i < name.length(); i++) {
			char c = name.charAt(i);
			boolean chinese = c >= 0x4e00 && c <= 0x9fa5;
			boolean letter = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
			if (!chinese && !letter) {
				return false;
			}
		}
		return true;
	}

	private int countLetter(String text) {
		int count = 0;
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
				count++;
			}
		}
		return count;
	}

	private int countDigit(String text) {
		int count = 0;
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			if (c >= '0' && c <= '9') {
				count++;
			}
		}
		return count;
	}

	private boolean hasUpper(String text) {
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			if (c >= 'A' && c <= 'Z') {
				return true;
			}
		}
		return false;
	}

	private boolean hasLower(String text) {
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			if (c >= 'a' && c <= 'z') {
				return true;
			}
		}
		return false;
	}

	private boolean isBlank(String text) {
		return text == null || text.trim().isEmpty();
	}
}
