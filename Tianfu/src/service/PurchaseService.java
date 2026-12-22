package service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import bean.Employee;
import bean.Product;
import bean.PurchaseOrder;
import bean.PurchaseOrderItem;
import bean.Supplier;
import bean.User;
import dao.PurchaseDao;
import util.DBUtility;

public class PurchaseService {

	private static final Object ORDER_NO_LOCK = new Object();
	private static final ConcurrentHashMap<Integer, ReentrantLock> orderLocks = new ConcurrentHashMap<Integer, ReentrantLock>();
	private final PurchaseDao purchaseDao = new PurchaseDao();

	PurchaseService() {
	}

	private ReentrantLock orderLock(int id) {
		return orderLocks.computeIfAbsent(Integer.valueOf(id), key -> new ReentrantLock());
	}

	public List<PurchaseOrder> listOrders(User operator, String orderNo, String remark,
			Integer supplierId, Integer productId, Integer qty, BigDecimal amount, String status,
			Integer creatorId, Integer assigneeId, Integer receiveAssigneeId, String receivedDate)
			throws BusinessException {
		if (!operator.canViewPurchases()) {
			throw new BusinessException("没有查看采购单的权限");
		}
		try {
			Integer scopeDepartment = null;
			Integer scopeEmployee = null;
			Integer scopeReceiveEmployee = null;
			if (operator.isBoss()) {
				// 老板查看全部
			} else if ("LOG".equals(operator.getDepartmentCode())) {
				if (!operator.isManager()) {
					scopeReceiveEmployee = operator.getEmployeeId();
				}
			} else if (operator.isManager() && "PUR".equals(operator.getDepartmentCode())) {
				scopeDepartment = operator.getDepartmentId();
			} else if ("PUR".equals(operator.getDepartmentCode())) {
				scopeDepartment = operator.getDepartmentId();
				scopeEmployee = operator.getEmployeeId();
			}
			return purchaseDao.listOrders(orderNo, remark, supplierId, productId, qty, amount, status,
					creatorId, assigneeId, receiveAssigneeId, receivedDate, scopeDepartment, scopeEmployee,
					scopeReceiveEmployee);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public PurchaseOrder findOrder(User operator, int id) throws BusinessException {
		PurchaseOrder order = findOrderOrThrow(id);
		if (!canViewOrder(operator, order)) {
			throw new BusinessException("没有查看该采购单的权限");
		}
		return order;
	}

	public int addOrder(User operator, int supplierId, int productId, int quantity,
			Integer assigneeId, String remark) throws BusinessException {
		if (!operator.canManagePurchase()) {
			throw new BusinessException("没有新增采购单的权限");
		}
		if (quantity <= 0) {
			throw new BusinessException("quantity", "采购数量必须大于0");
		}
		try {
			Supplier supplier = ServiceRegistry.masterService().findSupplier(supplierId);
			if (supplier == null || !"ACTIVE".equals(supplier.getStatus())) {
				throw new BusinessException("supplierId", "供应商不存在或已停用");
			}
			Product product = ServiceRegistry.masterService().findProduct(productId);
			if (product == null || !"ACTIVE".equals(product.getStatus())) {
				throw new BusinessException("productId", "商品不存在或已停用");
			}
			Integer finalAssignee = assigneeId;
			if (operator.isManager()) {
				if (finalAssignee == null) {
					throw new BusinessException("assigneeId", "请选择本部门普通员工作为负责人");
				}
				if (finalAssignee.intValue() == operator.getEmployeeId()) {
					throw new BusinessException("assigneeId", "经理不能把单据负责人设为自己");
				}
				Employee assignee = ServiceRegistry.userService().findEmployeeById(finalAssignee.intValue());
				if (assignee == null || !"ACTIVE".equals(assignee.getStatus())
						|| !"STAFF".equals(assignee.getRole())
						|| assignee.getDepartmentId() != operator.getDepartmentId()) {
					throw new BusinessException("assigneeId", "负责人必须是本部门在职普通员工");
				}
			} else {
				finalAssignee = operator.getEmployeeId();
			}
			BigDecimal price = product.getPurchasePrice();
			BigDecimal amount = price.multiply(new BigDecimal(quantity));

			PurchaseOrder order = new PurchaseOrder();
			order.setSupplierId(supplierId);
			order.setStatus("PENDING_RECEIPT");
			order.setTotalAmount(amount);
			order.setDepartmentId(operator.getDepartmentId());
			order.setCreatedBy(operator.getEmployeeId());
			order.setAssigneeId(finalAssignee);
			order.setRemark(remark == null ? "" : remark.trim());

			PurchaseOrderItem item = new PurchaseOrderItem();
			item.setProductId(productId);
			item.setQuantity(quantity);
			item.setPrice(price);
			item.setAmount(amount);

			synchronized (ORDER_NO_LOCK) {
				order.setOrderNo(newOrderNo("PO"));
				Connection con = DBUtility.getConnection();
				try {
					con.setAutoCommit(false);
					int id = purchaseDao.insertOrder(con, order, item);
					con.commit();
					return id;
				} catch (SQLException ex) {
					con.rollback();
					throw ex;
				} finally {
					con.close();
				}
			}
		} catch (SQLException e) {
			throw new BusinessException("新增采购单失败，请稍后重试");
		}
	}

	public void deleteOrder(User operator, int id) throws BusinessException {
		ReentrantLock lock = orderLock(id);
		lock.lock();
		try {
		PurchaseOrder order = findOrderOrThrow(id);
		if (!"PENDING_RECEIPT".equals(order.getStatus())) {
			throw new BusinessException("已入库的采购单不能删除");
		}
		if (!operator.canManagePurchase()) {
			throw new BusinessException("没有删除采购单的权限");
		}
		if (!canViewOrder(operator, order)) {
			throw new BusinessException("没有删除该采购单的权限");
		}
		try {
			Connection con = DBUtility.getConnection();
			try {
				con.setAutoCommit(false);
				int rows = purchaseDao.deletePendingOrder(con, id);
				if (rows == 0) {
					throw new BusinessException("采购单状态已变化，不能删除");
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
			throw new BusinessException("删除采购单失败，请稍后重试");
		}
		} finally {
			lock.unlock();
		}
	}

	public void assignReceiver(User operator, int id, int employeeId) throws BusinessException {
		if (!(operator.isManager() && "LOG".equals(operator.getDepartmentCode()))) {
			throw new BusinessException("只有仓储经理可以指派收货人");
		}
		ReentrantLock lock = orderLock(id);
		lock.lock();
		try {
		PurchaseOrder order = findOrderOrThrow(id);
		if (!"PENDING_RECEIPT".equals(order.getStatus())) {
			throw new BusinessException("该采购单已经入库或已取消，不能指派");
		}
		try {
			Employee target = ServiceRegistry.userService().findEmployeeById(employeeId);
			if (target == null || !"ACTIVE".equals(target.getStatus())
					|| !"STAFF".equals(target.getRole()) || !"LOG".equals(target.getDepartmentCode())) {
				throw new BusinessException("employeeId", "收货人必须是本部门在职普通员工");
			}
			Connection con = DBUtility.getConnection();
			try {
				con.setAutoCommit(false);
				int rows = purchaseDao.updateReceiveAssignee(con, id, employeeId);
				if (rows == 0) {
					throw new BusinessException("采购单状态已变化，请刷新后重试");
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
			throw new BusinessException("指派收货人失败，请稍后重试");
		}
		} finally {
			lock.unlock();
		}
	}

	public void receiveOrder(User operator, int id) throws BusinessException {
		if (!"LOG".equals(operator.getDepartmentCode())) {
			throw new BusinessException("只有仓储物流部可以验收入库");
		}
		if (!operator.isStaff()) {
			throw new BusinessException("只有被指派的仓管员可以确认收货，仓储经理只负责指派");
		}
		ReentrantLock lock = orderLock(id);
		lock.lock();
		try {
		PurchaseOrder order = findOrderOrThrow(id);
		if (!"PENDING_RECEIPT".equals(order.getStatus())) {
			throw new BusinessException("该采购单已经入库或已取消");
		}
		if (order.getReceiveAssigneeId() == null
				|| order.getReceiveAssigneeId().intValue() != operator.getEmployeeId()) {
			throw new BusinessException("该采购单没有指派给你，不能收货");
		}
		Connection con = null;
		try {
			con = DBUtility.getConnection();
			con.setAutoCommit(false);
			PurchaseOrder dbOrder = purchaseDao.findOrderById(con, id);
			if (dbOrder == null || !"PENDING_RECEIPT".equals(dbOrder.getStatus())) {
				throw new BusinessException("采购单状态已变化，请刷新后重试");
			}
			if (operator.isStaff() && (dbOrder.getReceiveAssigneeId() == null
					|| dbOrder.getReceiveAssigneeId().intValue() != operator.getEmployeeId())) {
				throw new BusinessException("该采购单没有指派给你，不能收货");
			}
			List<PurchaseOrderItem> items = purchaseDao.listItems(con, id);
			if (items.isEmpty()) {
				throw new BusinessException("采购单没有商品明细");
			}
			for (PurchaseOrderItem item : items) {
				ServiceRegistry.inventoryService().increase(con, item.getProductId(), item.getQuantity());
			}
			int rows = purchaseDao.markReceived(con, id, operator.getEmployeeId(),
					new Timestamp(System.currentTimeMillis()));
			if (rows == 0) {
				throw new BusinessException("采购单状态已变化，请刷新后重试");
			}
			con.commit();
		} catch (SQLException e) {
			if (con != null) {
				try {
					con.rollback();
				} catch (SQLException ignored) {
				}
			}
			throw new BusinessException("验收入库失败，请稍后重试");
		} catch (BusinessException e) {
			if (con != null) {
				try {
					con.rollback();
				} catch (SQLException ignored) {
				}
			}
			throw e;
		} finally {
			if (con != null) {
				try {
					con.close();
				} catch (SQLException ignored) {
				}
			}
		}
		} finally {
			lock.unlock();
		}
	}

	private PurchaseOrder findOrderOrThrow(int id) throws BusinessException {
		try {
			PurchaseOrder order = purchaseDao.findOrderById(id);
			if (order == null) {
				throw new BusinessException("采购单不存在");
			}
			return order;
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	private boolean canViewOrder(User operator, PurchaseOrder order) {
		if (operator.isBoss()) {
			return true;
		}
		if ("LOG".equals(operator.getDepartmentCode())) {
			if (operator.isManager()) {
				return true;
			}
			return order.getReceiveAssigneeId() != null
					&& order.getReceiveAssigneeId().intValue() == operator.getEmployeeId();
		}
		if (!"PUR".equals(operator.getDepartmentCode())) {
			return false;
		}
		if (operator.isManager()) {
			return order.getDepartmentId() == operator.getDepartmentId();
		}
		return order.getCreatedBy() == operator.getEmployeeId()
				|| (order.getAssigneeId() != null
						&& order.getAssigneeId().intValue() == operator.getEmployeeId());
	}

	public String exportTxt(User operator, String orderNo, String remark, Integer supplierId,
			String status) throws BusinessException {
		StringBuilder sb = new StringBuilder();
		sb.append('\uFEFF');
		List<PurchaseOrder> orders = listOrders(operator, orderNo, remark, supplierId, null, null, null,
				status, null, null, null, null);
		for (PurchaseOrder order : orders) {
			if (order.getItems() == null || order.getItems().isEmpty()) {
				sb.append(String.join("\t",
						order.getOrderNo(),
						order.getSupplierName() == null ? "" : order.getSupplierName(),
						"", "", "",
						order.getTotalAmount() == null ? "" : order.getTotalAmount().toPlainString(),
						order.getStatusLabel(),
						order.getCreatedByName() == null ? "" : order.getCreatedByName(),
						order.getAssigneeName() == null ? "" : order.getAssigneeName(),
						order.getReceiveAssigneeName() == null ? "" : order.getReceiveAssigneeName(),
						order.getReceivedByName() == null ? "" : order.getReceivedByName(),
						order.getReceivedAt() == null ? "" : order.getReceivedAt().toString(),
						order.getRemark() == null ? "" : order.getRemark()));
			} else {
				for (PurchaseOrderItem item : order.getItems()) {
					sb.append(String.join("\t",
							order.getOrderNo(),
							order.getSupplierName() == null ? "" : order.getSupplierName(),
							item.getProductName() == null ? "" : item.getProductName(),
							String.valueOf(item.getQuantity()),
							item.getPrice() == null ? "" : item.getPrice().toPlainString(),
							item.getAmount() == null ? "" : item.getAmount().toPlainString(),
							order.getStatusLabel(),
							order.getCreatedByName() == null ? "" : order.getCreatedByName(),
							order.getAssigneeName() == null ? "" : order.getAssigneeName(),
							order.getReceiveAssigneeName() == null ? "" : order.getReceiveAssigneeName(),
							order.getReceivedByName() == null ? "" : order.getReceivedByName(),
							order.getReceivedAt() == null ? "" : order.getReceivedAt().toString(),
							order.getRemark() == null ? "" : order.getRemark()));
				}
			}
			sb.append('\n');
		}
		return sb.toString();
	}

	private String newOrderNo(String prefix) {
		return prefix + new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
	}
}
