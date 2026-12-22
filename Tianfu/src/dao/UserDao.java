package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import bean.Employee;
import bean.EmploymentHistory;
import bean.User;
import util.DBUtility;

public class UserDao {

	private static final String LOGIN_SELECT = "SELECT a.id account_id, a.username, a.password, "
			+ "a.status account_status, "
			+ "e.id employee_id, e.emp_no, e.name, e.phone, e.email, e.dept_id, "
			+ "e.role, e.status employee_status, e.hire_date, e.leave_date, "
			+ "d.code dept_code, d.name dept_name "
			+ "FROM account a "
			+ "JOIN employee e ON a.employee_id = e.id "
			+ "JOIN department d ON e.dept_id = d.id ";

	private static final String EMPLOYEE_SELECT = "SELECT e.id, e.emp_no, e.name, e.phone, e.email, "
			+ "e.dept_id, e.role, e.status, e.hire_date, e.leave_date, "
			+ "e.created_by, e.created_at, d.code dept_code, d.name dept_name, "
			+ "a.username account_username, a.status account_status "
			+ "FROM employee e "
			+ "JOIN department d ON e.dept_id = d.id "
			+ "LEFT JOIN account a ON a.employee_id = e.id ";

	public User findLoginByUsername(String username) throws SQLException {
		String sql = LOGIN_SELECT + "WHERE a.username = ?";
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, username);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapLoginUser(rs);
				}
			}
		}
		return null;
	}

	public User findLoginByAccountId(int accountId) throws SQLException {
		String sql = LOGIN_SELECT + "WHERE a.id = ?";
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, accountId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapLoginUser(rs);
				}
			}
		}
		return null;
	}

	public boolean isActive(int employeeId) throws SQLException {
		String sql = "SELECT 1 FROM account a JOIN employee e ON a.employee_id = e.id "
				+ "WHERE e.id = ? AND a.status = 'ACTIVE' AND e.status = 'ACTIVE'";
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, employeeId);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}

	public boolean usernameExists(String username) throws SQLException {
		try (Connection con = DBUtility.getConnection()) {
			return usernameExists(con, username);
		}
	}

	public boolean usernameExists(Connection con, String username) throws SQLException {
		String sql = "SELECT 1 FROM account WHERE username = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, username);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}

	public boolean usernameExistsExcept(String username, int employeeId) throws SQLException {
		try (Connection con = DBUtility.getConnection()) {
			return usernameExistsExcept(con, username, employeeId);
		}
	}

	public boolean usernameExistsExcept(Connection con, String username, int employeeId) throws SQLException {
		String sql = "SELECT 1 FROM account WHERE username = ? AND employee_id <> ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, username);
			ps.setInt(2, employeeId);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}

	public Employee findEmployeeById(int id) throws SQLException {
		String sql = EMPLOYEE_SELECT + "WHERE e.id = ?";
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapEmployee(rs);
				}
			}
		}
		return null;
	}

	public List<Employee> listEmployees(String empNo, String name, String phone, String email,
			Integer departmentId, String role, String status, String hireDate, Integer scopeDepartmentId,
			Integer scopeEmployeeId, boolean includeBoss) throws SQLException {
		StringBuilder sql = new StringBuilder(EMPLOYEE_SELECT);
		List<Object> params = new ArrayList<Object>();
		sql.append("WHERE 1 = 1 ");
		if (!includeBoss) {
			sql.append("AND e.role <> 'BOSS' ");
		}
		if (scopeDepartmentId != null) {
			sql.append("AND e.dept_id = ? ");
			params.add(scopeDepartmentId);
		}
		if (scopeEmployeeId != null) {
			sql.append("AND e.id = ? ");
			params.add(scopeEmployeeId);
		}
		if (notBlank(empNo)) {
			sql.append("AND e.emp_no LIKE ? ");
			params.add("%" + empNo.trim() + "%");
		}
		if (notBlank(name)) {
			sql.append("AND e.name LIKE ? ");
			params.add("%" + name.trim() + "%");
		}
		if (notBlank(phone)) {
			sql.append("AND e.phone LIKE ? ");
			params.add("%" + phone.trim() + "%");
		}
		if (notBlank(email)) {
			sql.append("AND e.email LIKE ? ");
			params.add("%" + email.trim() + "%");
		}
		if (departmentId != null) {
			sql.append("AND e.dept_id = ? ");
			params.add(departmentId);
		}
		if (notBlank(role)) {
			sql.append("AND e.role = ? ");
			params.add(role);
		}
		if (notBlank(status)) {
			sql.append("AND e.status = ? ");
			params.add(status);
		}
		if (notBlank(hireDate)) {
			sql.append("AND e.hire_date = ? ");
			params.add(hireDate);
		}
		sql.append("ORDER BY e.dept_id, FIELD(e.role, 'BOSS', 'MANAGER', 'STAFF'), e.id");

		List<Employee> list = new ArrayList<Employee>();
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql.toString())) {
			for (int i = 0; i < params.size(); i++) {
				ps.setObject(i + 1, params.get(i));
			}
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					list.add(mapEmployee(rs));
				}
			}
		}
		return list;
	}

	public Integer findBossId() throws SQLException {
		String sql = "SELECT id FROM employee WHERE role = 'BOSS' ORDER BY id LIMIT 1";
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			return rs.next() ? Integer.valueOf(rs.getInt(1)) : null;
		}
	}

	public List<Employee> listHrManagers(String empNo, String name, String phone, String email,
			String status, String hireDate) throws SQLException {
		StringBuilder sql = new StringBuilder(EMPLOYEE_SELECT);
		List<Object> params = new ArrayList<Object>();
		sql.append("WHERE d.code = 'HR' AND e.role = 'MANAGER' ");
		if (notBlank(empNo)) {
			sql.append("AND e.emp_no LIKE ? ");
			params.add("%" + empNo.trim() + "%");
		}
		if (notBlank(name)) {
			sql.append("AND e.name LIKE ? ");
			params.add("%" + name.trim() + "%");
		}
		if (notBlank(phone)) {
			sql.append("AND e.phone LIKE ? ");
			params.add("%" + phone.trim() + "%");
		}
		if (notBlank(email)) {
			sql.append("AND e.email LIKE ? ");
			params.add("%" + email.trim() + "%");
		}
		if (notBlank(status)) {
			sql.append("AND e.status = ? ");
			params.add(status);
		}
		if (notBlank(hireDate)) {
			sql.append("AND e.hire_date = ? ");
			params.add(hireDate);
		}
		sql.append("ORDER BY e.id");
		List<Employee> list = new ArrayList<Employee>();
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql.toString())) {
			for (int i = 0; i < params.size(); i++) {
				ps.setObject(i + 1, params.get(i));
			}
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					list.add(mapEmployee(rs));
				}
			}
		}
		return list;
	}

	private boolean notBlank(String value) {
		return value != null && !value.trim().isEmpty();
	}

	public List<Employee> listActiveEmployeesByDepartment(int departmentId) throws SQLException {
		String sql = EMPLOYEE_SELECT + "WHERE e.dept_id = ? AND e.status = 'ACTIVE' "
				+ "AND e.role = 'STAFF' ORDER BY e.id";
		List<Employee> list = new ArrayList<Employee>();
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, departmentId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					list.add(mapEmployee(rs));
				}
			}
		}
		return list;
	}

	public List<Employee> listActiveStaffByDepartmentCode(String code) throws SQLException {
		String sql = EMPLOYEE_SELECT + "WHERE d.code = ? AND e.status = 'ACTIVE' AND e.role = 'STAFF' ORDER BY e.id";
		List<Employee> list = new ArrayList<Employee>();
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, code);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					list.add(mapEmployee(rs));
				}
			}
		}
		return list;
	}

	public List<Employee> listAllActiveEmployees() throws SQLException {
		String sql = EMPLOYEE_SELECT + "WHERE e.status = 'ACTIVE' ORDER BY e.dept_id, e.id";
		List<Employee> list = new ArrayList<Employee>();
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				list.add(mapEmployee(rs));
			}
		}
		return list;
	}

	public List<EmploymentHistory> listHistory(int employeeId) throws SQLException {
		String sql = "SELECT h.id, h.employee_id, h.event_type, h.event_date, h.dept_id, "
				+ "h.operator_id, h.remark, d.name dept_name, op.name operator_name "
				+ "FROM employment_history h "
				+ "LEFT JOIN department d ON h.dept_id = d.id "
				+ "LEFT JOIN employee op ON h.operator_id = op.id "
				+ "WHERE h.employee_id = ? ORDER BY h.event_date DESC, h.id DESC";
		List<EmploymentHistory> list = new ArrayList<EmploymentHistory>();
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, employeeId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					EmploymentHistory h = new EmploymentHistory();
					h.setId(rs.getInt("id"));
					h.setEmployeeId(rs.getInt("employee_id"));
					h.setEventType(rs.getString("event_type"));
					h.setEventDate(rs.getTimestamp("event_date"));
					int departmentId = rs.getInt("dept_id");
					h.setDepartmentId(rs.wasNull() ? null : departmentId);
					h.setDepartmentName(rs.getString("dept_name"));
					int opId = rs.getInt("operator_id");
					h.setOperatorId(rs.wasNull() ? null : opId);
					h.setOperatorName(rs.getString("operator_name"));
					h.setRemark(rs.getString("remark"));
					list.add(h);
				}
			}
		}
		return list;
	}

	public int insertEmployee(Connection con, Employee e) throws SQLException {
		String sql = "INSERT INTO employee (emp_no, name, phone, email, dept_id, "
				+ "role, status, hire_date, created_by) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
		try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, e.getEmployeeNo());
			ps.setString(2, e.getName());
			ps.setString(3, e.getPhone());
			ps.setString(4, e.getEmail());
			ps.setInt(5, e.getDepartmentId());
			ps.setString(6, e.getRole());
			ps.setString(7, e.getStatus());
			ps.setDate(8, e.getHireDate());
			if (e.getCreatedBy() == null) {
				ps.setNull(9, java.sql.Types.INTEGER);
			} else {
				ps.setInt(9, e.getCreatedBy());
			}
			ps.executeUpdate();
			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		}
		return 0;
	}

	public void insertAccount(Connection con, int employeeId, String username, String password,
			String status) throws SQLException {
		String sql = "INSERT INTO account (username, password, employee_id, status) VALUES (?, ?, ?, ?)";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, username);
			ps.setString(2, password);
			ps.setInt(3, employeeId);
			ps.setString(4, status);
			ps.executeUpdate();
		}
	}

	public void insertHistory(Connection con, EmploymentHistory h) throws SQLException {
		String sql = "INSERT INTO employment_history (employee_id, event_type, dept_id, operator_id, remark) "
				+ "VALUES (?, ?, ?, ?, ?)";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, h.getEmployeeId());
			ps.setString(2, h.getEventType());
			if (h.getDepartmentId() == null) {
				ps.setNull(3, java.sql.Types.INTEGER);
			} else {
				ps.setInt(3, h.getDepartmentId());
			}
			if (h.getOperatorId() == null) {
				ps.setNull(4, java.sql.Types.INTEGER);
			} else {
				ps.setInt(4, h.getOperatorId());
			}
			ps.setString(5, h.getRemark());
			ps.executeUpdate();
		}
	}

	public void updateEmployeeBasic(Connection con, Employee e) throws SQLException {
		String sql = "UPDATE employee SET name = ?, phone = ?, email = ? WHERE id = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, e.getName());
			ps.setString(2, e.getPhone());
			ps.setString(3, e.getEmail());
			ps.setInt(4, e.getId());
			ps.executeUpdate();
		}
	}

	public void updateOwnContact(Connection con, int employeeId, String phone, String email)
			throws SQLException {
		String sql = "UPDATE employee SET phone = ?, email = ? WHERE id = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, phone);
			ps.setString(2, email);
			ps.setInt(3, employeeId);
			ps.executeUpdate();
		}
	}

	public String nextEmployeeNo(Connection con) throws SQLException {
		String sql = "SELECT CONCAT('E', LPAD(COALESCE(MAX(id), 0) + 1, 4, '0')) FROM employee";
		try (PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			if (rs.next()) {
				return rs.getString(1);
			}
		}
		return "E0001";
	}

	public void updateEmployeeDepartmentRole(Connection con, int id, int departmentId, String role)
			throws SQLException {
		String sql = "UPDATE employee SET dept_id = ?, role = ? WHERE id = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, departmentId);
			ps.setString(2, role);
			ps.setInt(3, id);
			ps.executeUpdate();
		}
	}

	public void updateEmployeeStatus(Connection con, int id, String status, Date leaveDate) throws SQLException {
		String sql = "UPDATE employee SET status = ?, leave_date = ? WHERE id = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, status);
			if (leaveDate == null) {
				ps.setNull(2, java.sql.Types.DATE);
			} else {
				ps.setDate(2, leaveDate);
			}
			ps.setInt(3, id);
			ps.executeUpdate();
		}
	}

	public void updateAccountStatus(Connection con, int employeeId, String status) throws SQLException {
		String sql = "UPDATE account SET status = ? WHERE employee_id = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, status);
			ps.setInt(2, employeeId);
			ps.executeUpdate();
		}
	}

	public void updateAccountPassword(Connection con, int employeeId, String password)
			throws SQLException {
		String sql = "UPDATE account SET password = ? WHERE employee_id = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, password);
			ps.setInt(2, employeeId);
			ps.executeUpdate();
		}
	}

	public void updateAccountUsername(Connection con, int employeeId, String username) throws SQLException {
		String sql = "UPDATE account SET username = ? WHERE employee_id = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, username);
			ps.setInt(2, employeeId);
			ps.executeUpdate();
		}
	}

	private User mapLoginUser(ResultSet rs) throws SQLException {
		User user = new User();
		user.setId(rs.getInt("account_id"));
		user.setUsername(rs.getString("username"));
		user.setPassword(rs.getString("password"));
		user.setAccountStatus(rs.getString("account_status"));
		user.setEmployeeId(rs.getInt("employee_id"));
		user.setEmployeeNo(rs.getString("emp_no"));
		user.setName(rs.getString("name"));
		user.setPhone(rs.getString("phone"));
		user.setEmail(rs.getString("email"));
		user.setDepartmentId(rs.getInt("dept_id"));
		user.setRole(rs.getString("role"));
		user.setEmployeeStatus(rs.getString("employee_status"));
		user.setDepartmentCode(rs.getString("dept_code"));
		user.setDepartmentName(rs.getString("dept_name"));
		return user;
	}

	private Employee mapEmployee(ResultSet rs) throws SQLException {
		Employee e = new Employee();
		e.setId(rs.getInt("id"));
		e.setEmployeeNo(rs.getString("emp_no"));
		e.setName(rs.getString("name"));
		e.setPhone(rs.getString("phone"));
		e.setEmail(rs.getString("email"));
		e.setDepartmentId(rs.getInt("dept_id"));
		e.setDepartmentCode(rs.getString("dept_code"));
		e.setDepartmentName(rs.getString("dept_name"));
		e.setRole(rs.getString("role"));
		e.setStatus(rs.getString("status"));
		e.setHireDate(rs.getDate("hire_date"));
		e.setLeaveDate(rs.getDate("leave_date"));
		e.setCreatedAt(rs.getTimestamp("created_at"));
		int createdBy = rs.getInt("created_by");
		e.setCreatedBy(rs.wasNull() ? null : createdBy);
		e.setAccountUsername(rs.getString("account_username"));
		e.setAccountStatus(rs.getString("account_status"));
		return e;
	}
}
