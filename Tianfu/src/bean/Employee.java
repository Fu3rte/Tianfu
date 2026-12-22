package bean;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Employee {
	private int id;
	private String employeeNo;
	private String name;
	private String phone;
	private String email;
	private int departmentId;
	private String departmentCode;
	private String departmentName;
	private String role;
	private String status;
	private Date hireDate;
	private Date leaveDate;
	private Timestamp createdAt;
	private Integer createdBy;
	private String accountUsername;
	private String accountStatus;
	private boolean editable;
	private List<EmploymentHistory> history = new ArrayList<EmploymentHistory>();

	public Employee() {
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getEmployeeNo() {
		return employeeNo;
	}

	public void setEmployeeNo(String employeeNo) {
		this.employeeNo = employeeNo;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public int getDepartmentId() {
		return departmentId;
	}

	public void setDepartmentId(int departmentId) {
		this.departmentId = departmentId;
	}

	public String getDepartmentCode() {
		return departmentCode;
	}

	public void setDepartmentCode(String departmentCode) {
		this.departmentCode = departmentCode;
	}

	public String getDepartmentName() {
		return departmentName;
	}

	public void setDepartmentName(String departmentName) {
		this.departmentName = departmentName;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Date getHireDate() {
		return hireDate;
	}

	public void setHireDate(Date hireDate) {
		this.hireDate = hireDate;
	}

	public Date getLeaveDate() {
		return leaveDate;
	}

	public void setLeaveDate(Date leaveDate) {
		this.leaveDate = leaveDate;
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}

	public Integer getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(Integer createdBy) {
		this.createdBy = createdBy;
	}

	public String getAccountUsername() {
		return accountUsername;
	}

	public void setAccountUsername(String accountUsername) {
		this.accountUsername = accountUsername;
	}

	public String getAccountStatus() {
		return accountStatus;
	}

	public void setAccountStatus(String accountStatus) {
		this.accountStatus = accountStatus;
	}

	public List<EmploymentHistory> getHistory() {
		return history;
	}

	public void setHistory(List<EmploymentHistory> history) {
		this.history = history;
	}

	public boolean isEditable() {
		return editable;
	}

	public void setEditable(boolean editable) {
		this.editable = editable;
	}

	public boolean isBoss() {
		return "BOSS".equals(role);
	}

	public boolean isManager() {
		return "MANAGER".equals(role);
	}

	public boolean isStaff() {
		return "STAFF".equals(role);
	}

	public boolean isHrManager() {
		return isManager() && "HR".equals(departmentCode);
	}

	public boolean hasAccount() {
		return accountUsername != null && accountUsername.length() > 0;
	}

	public String getRoleLabel() {
		if (isBoss()) {
			return "老板";
		}
		if (isManager()) {
			return isHrManager() ? "HR" : "部门经理";
		}
		return "普通员工";
	}

	public String getStatusLabel() {
		if ("ACTIVE".equals(status)) {
			return "在职";
		}
		if ("LEFT".equals(status)) {
			return "离职";
		}
		return status == null ? "" : status;
	}

	public String getAccountStatusLabel() {
		if ("ACTIVE".equals(accountStatus)) {
			return "正常";
		}
		if ("DISABLED".equals(accountStatus)) {
			return "已禁用";
		}
		return hasAccount() ? "正常" : "未创建账号";
	}
}
