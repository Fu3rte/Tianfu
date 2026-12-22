package bean;

import java.sql.Timestamp;

public class EmploymentHistory {
	private int id;
	private int employeeId;
	private String eventType;
	private Timestamp eventDate;
	private Integer departmentId;
	private String departmentName;
	private Integer operatorId;
	private String operatorName;
	private String remark;

	public EmploymentHistory() {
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

	public String getEventType() {
		return eventType;
	}

	public void setEventType(String eventType) {
		this.eventType = eventType;
	}

	public Timestamp getEventDate() {
		return eventDate;
	}

	public void setEventDate(Timestamp eventDate) {
		this.eventDate = eventDate;
	}

	public Integer getDepartmentId() {
		return departmentId;
	}

	public void setDepartmentId(Integer departmentId) {
		this.departmentId = departmentId;
	}

	public String getDepartmentName() {
		return departmentName;
	}

	public void setDepartmentName(String departmentName) {
		this.departmentName = departmentName;
	}

	public Integer getOperatorId() {
		return operatorId;
	}

	public void setOperatorId(Integer operatorId) {
		this.operatorId = operatorId;
	}

	public String getOperatorName() {
		return operatorName;
	}

	public void setOperatorName(String operatorName) {
		this.operatorName = operatorName;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getEventLabel() {
		if ("HIRE".equals(eventType)) {
			return "入职";
		}
		if ("LEAVE".equals(eventType)) {
			return "离职";
		}
		if ("REHIRE".equals(eventType)) {
			return "复职";
		}
		if ("RESET".equals(eventType)) {
			return "重置密码";
		}
		if ("TRANSFER".equals(eventType)) {
			return "调整部门/角色";
		}
		return eventType == null ? "" : eventType;
	}
}
