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
import bean.SalesOrder;
import bean.SalesOrderItem;
import bean.Store;
import bean.User;
import dao.SalesDao;
import util.DBUtility;

public class SalesService {

	private static final Object ORDER_NO_LOCK = new Object();
	private static final ConcurrentHashMap<Integer, ReentrantLock> orderLocks = new ConcurrentHashMap<Integer, ReentrantLock>();
	private final SalesDao salesDao = new SalesDao();

	SalesService() {
	}

	private ReentrantLock orderLock(int id) {
		return orderLocks.computeIfAbsent(Integer.valueOf(id), key -> new ReentrantLock());
	}

	public List<SalesOrder> listOrders(User operator, String orderNo, String remark, Integer storeId,
			Integer productId, Integer qty, BigDecimal amount, String status, Integer creatorId,
			Integer assigneeId, Integer shipAssigneeId, String shippedDate) throws BusinessException {
		if (!operator.canViewSales()) {
			throw new BusinessException("没有查看销售单的权限");
		}
		try {
			Integer scopeDepartment = null;
			Integer scopeEmployee = null;
			Integer scopeShipEmployee = null;
			if (operator.isBoss()) {
				// 老板查看全部
			} else if ("LOG".equals(operator.getDepartmentCode())) {
				if (!operator.isManager()) {
					scopeShipEmployee = operator.getEmployeeId();
				}
			} else if (operator.isManager() && "OPS".equals(operator.getDepartmentCode())) {
				scopeDepartment = operator.getDepartmentId();
			} else if ("OPS".equals(operator.getDepartmentCode())) {
				scopeDepartment = operator.getDepartmentId();
				scopeEmployee = operator.getEmployeeId();
			}
			return salesDao.listOrders(orderNo, remark, storeId, productId, qty, amount, status,
					creatorId, assigneeId, shipAssigneeId, shippedDate, scopeDepartment, scopeEmployee,
					scopeShipEmployee);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public SalesOrder findOrder(User operator, int id) throws BusinessException {
		SalesOrder order = findOrderOrThrow(id);
		if (!canViewOrder(operator, order)) {
			throw new BusinessException("没有查看该销售单的权限");
		}
		return order;
	}

	public int addOrder(User operator, int storeId, int productId, int quantity,
			Integer assigneeId, String remark) throws BusinessException {
		if (!operator.canManageSales()) {
			throw new BusinessException("没有新增销售单的权限");
		}
		if (quantity <= 0) {
			throw new BusinessException("quantity", "要货数量必须大于0");
		}
		try {
			Store store = ServiceRegistry.masterService().findStore(storeId);
			if (store == null || !"ACTIVE".equals(store.getStatus())) {
				throw new BusinessException("storeId", "门店不存在或已停用");
			}
			Product product = ServiceRegistry.masterService().findProduct(productId);
			if (product == null || !"ACTIVE".equals(product.getStatus())) {
				throw new BusinessException("productId", "商品不存在或已停用");
			}
			Integer finalAssignee = assigneeId;
			if (operator.isManager()) {
				if (finalAssignee == null) {
					throw new BusinessException("assigneeId", "请选择本部门普通员工为负责人");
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
			BigDecimal price = product.getSalePrice();
			BigDecimal amount = price.multiply(new BigDecimal(quantity));
			BigDecimal cost = product.getPurchasePrice().multiply(new BigDecimal(quantity));

			SalesOrder order = new SalesOrder();
			order.setStoreId(storeId);
			order.setStatus("PENDING_SHIP");
			order.setTotalAmount(amount);
			order.setTotalCost(cost);
			order.setDepartmentId(operator.getDepartmentId());
			order.setCreatedBy(operator.getEmployeeId());
			order.setAssigneeId(finalAssignee);
			order.setRemark(remark == null ? "" : remark.trim());

			SalesOrderItem item = new SalesOrderItem();
			item.setProductId(productId);
			item.setQuantity(quantity);
			item.setPrice(price);
			item.setAmount(amount);

			synchronized (ORDER_NO_LOCK) {
				order.setOrderNo(newOrderNo("SO"));
				Connection con = DBUtility.getConnection();
				try {
					con.setAutoCommit(false);
					int id = salesDao.insertOrder(con, order, item);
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
			throw new BusinessException("新增销售单失败，请稍后重试");
		}
	}

	public void deleteOrder(User operator, int id) throws BusinessException {
		ReentrantLock lock = orderLock(id);
		lock.lock();
		try {
		SalesOrder order = findOrderOrThrow(id);
		if (!"PENDING_SHIP".equals(order.getStatus())) {
			throw new BusinessException("已出库的销售单不能删除");
		}
		if (!operator.canManageSales()) {
			throw new BusinessException("没有删除销售单的权限");
		}
		if (!canViewOrder(operator, order)) {
			throw new BusinessException("没有删除该销售单的权限");
		}
		try {
			Connection con = DBUtility.getConnection();
			try {
				con.setAutoCommit(false);
				int rows = salesDao.deletePendingOrder(con, id);
				if (rows == 0) {
					throw new BusinessException("销售单状态已变化，不能删除");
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
			throw new BusinessException("删除销售单失败，请稍后重试");
		}
		} finally {
			lock.unlock();
		}
	}

	public void assignShipper(User operator, int id, int employeeId) throws BusinessException {
		if (!(operator.isManager() && "LOG".equals(operator.getDepartmentCode()))) {
			throw new BusinessException("只有仓储经理可以指派发货人");
		}
		ReentrantLock lock = orderLock(id);
		lock.lock();
		try {
		SalesOrder order = findOrderOrThrow(id);
		if (!"PENDING_SHIP".equals(order.getStatus())) {
			throw new BusinessException("该销售单已经出库或已取消，不能指派");
		}
		try {
			Employee target = ServiceRegistry.userService().findEmployeeById(employeeId);
			if (target == null || !"ACTIVE".equals(target.getStatus())
					|| !"STAFF".equals(target.getRole()) || !"LOG".equals(target.getDepartmentCode())) {
				throw new BusinessException("employeeId", "发货人必须是本部门在职普通员工");
			}
			Connection con = DBUtility.getConnection();
			try {
				con.setAutoCommit(false);
				int rows = salesDao.updateShipAssignee(con, id, employeeId);
				if (rows == 0) {
					throw new BusinessException("销售单状态已变化，请刷新后重试");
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
			throw new BusinessException("指派发货人失败，请稍后重试");
		}
		} finally {
			lock.unlock();
		}
	}

	public void shipOrder(User operator, int id) throws BusinessException {
		if (!"LOG".equals(operator.getDepartmentCode())) {
			throw new BusinessException("只有仓储物流部可以配送出库");
		}
		if (!operator.isStaff()) {
			throw new BusinessException("只有被指派的仓管员可以确认发货，仓储经理只负责指派");
		}
		ReentrantLock lock = orderLock(id);
		lock.lock();
		try {
		SalesOrder order = findOrderOrThrow(id);
		if (!"PENDING_SHIP".equals(order.getStatus())) {
			throw new BusinessException("该销售单已经出库或已取消");
		}
		if (order.getShipAssigneeId() == null
				|| order.getShipAssigneeId().intValue() != operator.getEmployeeId()) {
			throw new BusinessException("该销售单没有指派给你，不能发货");
		}
		Connection con = null;
		try {
			con = DBUtility.getConnection();
			con.setAutoCommit(false);
			SalesOrder dbOrder = salesDao.findOrderById(con, id);
			if (dbOrder == null || !"PENDING_SHIP".equals(dbOrder.getStatus())) {
				throw new BusinessException("销售单状态已变化，请刷新后重试");
			}
			if (operator.isStaff() && (dbOrder.getShipAssigneeId() == null
					|| dbOrder.getShipAssigneeId().intValue() != operator.getEmployeeId())) {
				throw new BusinessException("该销售单没有指派给你，不能发货");
			}
			List<SalesOrderItem> items = salesDao.listItems(con, id);
			if (items.isEmpty()) {
				throw new BusinessException("销售单没有商品明细");
			}
			for (SalesOrderItem item : items) {
				if (!ServiceRegistry.inventoryService().decrease(con, item.getProductId(), item.getQuantity())) {
					throw new BusinessException("商品库存不足，不能出库");
				}
			}
			int rows = salesDao.markShipped(con, id, operator.getEmployeeId(),
					new Timestamp(System.currentTimeMillis()));
			if (rows == 0) {
				throw new BusinessException("销售单状态已变化，请刷新后重试");
			}
			con.commit();
		} catch (SQLException e) {
			if (con != null) {
				try {
					con.rollback();
				} catch (SQLException ignored) {
				}
			}
			throw new BusinessException("配送出库失败，请稍后重试");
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

	private SalesOrder findOrderOrThrow(int id) throws BusinessException {
		try {
			SalesOrder order = salesDao.findOrderById(id);
			if (order == null) {
				throw new BusinessException("销售单不存在");
			}
			return order;
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	private boolean canViewOrder(User operator, SalesOrder order) {
		if (operator.isBoss()) {
			return true;
		}
		if ("LOG".equals(operator.getDepartmentCode())) {
			if (operator.isManager()) {
				return true;
			}
			return order.getShipAssigneeId() != null
					&& order.getShipAssigneeId().intValue() == operator.getEmployeeId();
		}
		if (!"OPS".equals(operator.getDepartmentCode())) {
			return false;
		}
		if (operator.isManager()) {
			return order.getDepartmentId() == operator.getDepartmentId();
		}
		return order.getCreatedBy() == operator.getEmployeeId()
				|| (order.getAssigneeId() != null
						&& order.getAssigneeId().intValue() == operator.getEmployeeId());
	}

	private String newOrderNo(String prefix) {
		return prefix + new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
	}
}
