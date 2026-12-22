package bean;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class SalesOrder {
	private int id;
	private String orderNo;
	private int storeId;
	private String storeName;
	private String status;
	private BigDecimal totalAmount;
	private BigDecimal totalCost;
	private int departmentId;
	private int createdBy;
	private String createdByName;
	private Integer assigneeId;
	private String assigneeName;
	private Integer shipAssigneeId;
	private String shipAssigneeName;
	private Timestamp createdAt;
	private String shippedByName;
	private Timestamp shippedAt;
	private String remark;
	private boolean assignable;
	private boolean shippable;
	private boolean deletable;
	private List<SalesOrderItem> items = new ArrayList<SalesOrderItem>();

	public SalesOrder() {
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}

	public int getStoreId() {
		return storeId;
	}

	public void setStoreId(int storeId) {
		this.storeId = storeId;
	}

	public String getStoreName() {
		return storeName;
	}

	public void setStoreName(String storeName) {
		this.storeName = storeName;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(BigDecimal totalAmount) {
		this.totalAmount = totalAmount;
	}

	public BigDecimal getTotalCost() {
		return totalCost;
	}

	public void setTotalCost(BigDecimal totalCost) {
		this.totalCost = totalCost;
	}

	public int getDepartmentId() {
		return departmentId;
	}

	public void setDepartmentId(int departmentId) {
		this.departmentId = departmentId;
	}

	public int getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(int createdBy) {
		this.createdBy = createdBy;
	}

	public String getCreatedByName() {
		return createdByName;
	}

	public void setCreatedByName(String createdByName) {
		this.createdByName = createdByName;
	}

	public Integer getAssigneeId() {
		return assigneeId;
	}

	public void setAssigneeId(Integer assigneeId) {
		this.assigneeId = assigneeId;
	}

	public String getAssigneeName() {
		return assigneeName;
	}

	public void setAssigneeName(String assigneeName) {
		this.assigneeName = assigneeName;
	}

	public Integer getShipAssigneeId() {
		return shipAssigneeId;
	}

	public void setShipAssigneeId(Integer shipAssigneeId) {
		this.shipAssigneeId = shipAssigneeId;
	}

	public String getShipAssigneeName() {
		return shipAssigneeName;
	}

	public void setShipAssigneeName(String shipAssigneeName) {
		this.shipAssigneeName = shipAssigneeName;
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}

	public String getShippedByName() {
		return shippedByName;
	}

	public void setShippedByName(String shippedByName) {
		this.shippedByName = shippedByName;
	}

	public Timestamp getShippedAt() {
		return shippedAt;
	}

	public void setShippedAt(Timestamp shippedAt) {
		this.shippedAt = shippedAt;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public List<SalesOrderItem> getItems() {
		return items;
	}

	public void setItems(List<SalesOrderItem> items) {
		this.items = items;
	}

	public boolean isAssignable() {
		return assignable;
	}

	public void setAssignable(boolean assignable) {
		this.assignable = assignable;
	}

	public boolean isShippable() {
		return shippable;
	}

	public void setShippable(boolean shippable) {
		this.shippable = shippable;
	}

	public boolean isDeletable() {
		return deletable;
	}

	public void setDeletable(boolean deletable) {
		this.deletable = deletable;
	}

	public boolean canAssignShipperBy(User user) {
		return "PENDING_SHIP".equals(status) && user.isManager()
				&& "LOG".equals(user.getDepartmentCode());
	}

	public boolean canShipBy(User user) {
		return "PENDING_SHIP".equals(status) && "LOG".equals(user.getDepartmentCode())
				&& user.isStaff() && shipAssigneeId != null
				&& shipAssigneeId.intValue() == user.getEmployeeId();
	}

	public boolean canDeleteBy(User user) {
		if (!"PENDING_SHIP".equals(status) || !user.canManageSales()) {
			return false;
		}
		return user.isManager() || createdBy == user.getEmployeeId()
				|| (assigneeId != null && assigneeId.intValue() == user.getEmployeeId());
	}

	public String getStatusLabel() {
		if ("PENDING_SHIP".equals(status)) {
			return "待配送";
		}
		if ("SHIPPED".equals(status)) {
			return "已出库";
		}
		if ("CANCELLED".equals(status)) {
			return "已取消";
		}
		return status == null ? "" : status;
	}

	public String getFirstProductName() {
		if (items == null || items.isEmpty()) {
			return "";
		}
		return items.get(0).getProductName();
	}

	public int getTotalQuantity() {
		int total = 0;
		if (items != null) {
			for (SalesOrderItem item : items) {
				total += item.getQuantity();
			}
		}
		return total;
	}
}
