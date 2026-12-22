package bean;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PurchaseOrder {
	private int id;
	private String orderNo;
	private int supplierId;
	private String supplierName;
	private String status;
	private BigDecimal totalAmount;
	private int departmentId;
	private int createdBy;
	private String createdByName;
	private Integer assigneeId;
	private String assigneeName;
	private Integer receiveAssigneeId;
	private String receiveAssigneeName;
	private Timestamp createdAt;
	private String receivedByName;
	private Timestamp receivedAt;
	private String remark;
	private boolean assignable;
	private boolean receivable;
	private boolean deletable;
	private List<PurchaseOrderItem> items = new ArrayList<PurchaseOrderItem>();

	public PurchaseOrder() {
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

	public int getSupplierId() {
		return supplierId;
	}

	public void setSupplierId(int supplierId) {
		this.supplierId = supplierId;
	}

	public String getSupplierName() {
		return supplierName;
	}

	public void setSupplierName(String supplierName) {
		this.supplierName = supplierName;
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

	public Integer getReceiveAssigneeId() {
		return receiveAssigneeId;
	}

	public void setReceiveAssigneeId(Integer receiveAssigneeId) {
		this.receiveAssigneeId = receiveAssigneeId;
	}

	public String getReceiveAssigneeName() {
		return receiveAssigneeName;
	}

	public void setReceiveAssigneeName(String receiveAssigneeName) {
		this.receiveAssigneeName = receiveAssigneeName;
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}

	public String getReceivedByName() {
		return receivedByName;
	}

	public void setReceivedByName(String receivedByName) {
		this.receivedByName = receivedByName;
	}

	public Timestamp getReceivedAt() {
		return receivedAt;
	}

	public void setReceivedAt(Timestamp receivedAt) {
		this.receivedAt = receivedAt;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public List<PurchaseOrderItem> getItems() {
		return items;
	}

	public void setItems(List<PurchaseOrderItem> items) {
		this.items = items;
	}

	public boolean isAssignable() {
		return assignable;
	}

	public void setAssignable(boolean assignable) {
		this.assignable = assignable;
	}

	public boolean isReceivable() {
		return receivable;
	}

	public void setReceivable(boolean receivable) {
		this.receivable = receivable;
	}

	public boolean isDeletable() {
		return deletable;
	}

	public void setDeletable(boolean deletable) {
		this.deletable = deletable;
	}

	public boolean canAssignReceiverBy(User user) {
		return "PENDING_RECEIPT".equals(status) && user.isManager()
				&& "LOG".equals(user.getDepartmentCode());
	}

	public boolean canReceiveBy(User user) {
		return "PENDING_RECEIPT".equals(status) && "LOG".equals(user.getDepartmentCode())
				&& user.isStaff() && receiveAssigneeId != null
				&& receiveAssigneeId.intValue() == user.getEmployeeId();
	}

	public boolean canDeleteBy(User user) {
		if (!"PENDING_RECEIPT".equals(status) || !user.canManagePurchase()) {
			return false;
		}
		return user.isManager() || createdBy == user.getEmployeeId()
				|| (assigneeId != null && assigneeId.intValue() == user.getEmployeeId());
	}

	public String getStatusLabel() {
		if ("PENDING_RECEIPT".equals(status)) {
			return "待收货";
		}
		if ("RECEIVED".equals(status)) {
			return "已入库";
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
			for (PurchaseOrderItem item : items) {
				total += item.getQuantity();
			}
		}
		return total;
	}
}
