package bean;

public class User {
	private int id;
	private int employeeId;
	private String username;
	private String password;
	private String name;
	private String employeeNo;
	private String phone;
	private String email;
	private int departmentId;
	private String departmentCode;
	private String departmentName;
	private String role;
	private String employeeStatus;
	private String accountStatus;

	public User() {
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public int getEmployeeId() {
		return employeeId;
	}

	public void setEmployeeId(int employeeId) {
		this.employeeId = employeeId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmployeeNo() {
		return employeeNo;
	}

	public void setEmployeeNo(String employeeNo) {
		this.employeeNo = employeeNo;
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

	public String getEmployeeStatus() {
		return employeeStatus;
	}

	public void setEmployeeStatus(String employeeStatus) {
		this.employeeStatus = employeeStatus;
	}

	public String getAccountStatus() {
		return accountStatus;
	}

	public void setAccountStatus(String accountStatus) {
		this.accountStatus = accountStatus;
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

	public boolean isDepartment(String code) {
		return code != null && code.equals(departmentCode);
	}

	public boolean isBusinessManager() {
		return isManager() && !isHrManager();
	}

	public boolean canViewEmployeesPage() {
		return isBoss() || isHrManager() || isBusinessManager();
	}

	public boolean canViewSuppliers() {
		return isBoss() || isDepartment("PUR");
	}

	public boolean canViewProducts() {
		return isBoss() || isDepartment("PUR") || isDepartment("OPS") || isDepartment("LOG");
	}

	public boolean canViewStores() {
		return isBoss() || isDepartment("OPS");
	}

	public boolean canViewPurchases() {
		return isBoss() || isDepartment("PUR") || isDepartment("LOG");
	}

	public boolean canManagePurchase() {
		return isDepartment("PUR");
	}

	public boolean canViewSales() {
		return isBoss() || isDepartment("OPS") || isDepartment("LOG");
	}

	public boolean canManageSales() {
		return isDepartment("OPS");
	}

	public boolean canViewInventory() {
		return isBoss() || isBusinessManager() || (isDepartment("LOG") && isStaff());
	}

	public boolean canManageSuppliers() {
		return isManager() && isDepartment("PUR");
	}

	public boolean canManageProducts() {
		return isManager() && isDepartment("PUR");
	}

	public boolean canManageStores() {
		return isManager() && isDepartment("OPS");
	}

	public boolean canImportMasterData() {
		return isManager() && isDepartment("PUR");
	}

	public boolean canExportPurchase() {
		return isBoss() || (isManager() && isDepartment("PUR"));
	}

	public boolean canExportInventory() {
		return isBoss() || (isManager() && isDepartment("LOG"));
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
}
