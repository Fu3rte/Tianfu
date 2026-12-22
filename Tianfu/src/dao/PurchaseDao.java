package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import bean.PurchaseOrder;
import bean.PurchaseOrderItem;
import util.DBUtility;

public class PurchaseDao {

	private static final String ORDER_SELECT = "SELECT o.id, o.order_no, o.supplier_id, s.name supplier_name, "
			+ "o.status, o.total_amount, o.dept_id, "
			+ "o.created_by, cb.name created_by_name, o.assignee_id, ab.name assignee_name, "
			+ "o.receive_assignee_id, ra.name receive_assignee_name, "
			+ "o.created_at, rb.name received_by_name, o.received_at, o.remark "
			+ "FROM purchase_order o "
			+ "JOIN supplier s ON o.supplier_id = s.id "
			+ "JOIN employee cb ON o.created_by = cb.id "
			+ "LEFT JOIN employee ab ON o.assignee_id = ab.id "
			+ "LEFT JOIN employee ra ON o.receive_assignee_id = ra.id "
			+ "LEFT JOIN employee rb ON o.received_by = rb.id ";

	public List<PurchaseOrder> listOrders(String orderNo, String remark, Integer supplierId,
			Integer productId, Integer qty, java.math.BigDecimal amount, String status, Integer creatorId,
			Integer assigneeId, Integer receiveAssigneeId, String receivedDate, Integer scopeDepartmentId,
			Integer scopeEmployeeId, Integer scopeReceiveEmployeeId) throws SQLException {
		StringBuilder sql = new StringBuilder(ORDER_SELECT);
		List<Object> params = new ArrayList<Object>();
		sql.append("WHERE 1 = 1 ");
		if (notBlank(orderNo)) {
			sql.append("AND o.order_no LIKE ? ");
			params.add("%" + orderNo.trim() + "%");
		}
		if (notBlank(remark)) {
			sql.append("AND o.remark LIKE ? ");
			params.add("%" + remark.trim() + "%");
		}
		if (supplierId != null) {
			sql.append("AND o.supplier_id = ? ");
			params.add(supplierId);
		}
		if (productId != null) {
			sql.append("AND o.id IN (SELECT order_id FROM purchase_order_item WHERE product_id = ?) ");
			params.add(productId);
		}
		if (qty != null) {
			sql.append("AND o.id IN (SELECT order_id FROM purchase_order_item GROUP BY order_id HAVING SUM(qty) = ?) ");
			params.add(qty);
		}
		if (amount != null) {
			sql.append("AND o.total_amount = ? ");
			params.add(amount);
		}
		if (notBlank(status)) {
			sql.append("AND o.status = ? ");
			params.add(status);
		}
		if (creatorId != null) {
			sql.append("AND o.created_by = ? ");
			params.add(creatorId);
		}
		if (assigneeId != null) {
			sql.append("AND o.assignee_id = ? ");
			params.add(assigneeId);
		}
		if (receiveAssigneeId != null) {
			sql.append("AND o.receive_assignee_id = ? ");
			params.add(receiveAssigneeId);
		}
		if (notBlank(receivedDate)) {
			sql.append("AND DATE(o.received_at) = ? ");
			params.add(receivedDate);
		}
		if (scopeDepartmentId != null) {
			sql.append("AND o.dept_id = ? ");
			params.add(scopeDepartmentId);
		}
		if (scopeEmployeeId != null) {
			sql.append("AND (o.created_by = ? OR o.assignee_id = ?) ");
			params.add(scopeEmployeeId);
			params.add(scopeEmployeeId);
		}
		if (scopeReceiveEmployeeId != null) {
			sql.append("AND o.receive_assignee_id = ? ");
			params.add(scopeReceiveEmployeeId);
		}
		sql.append("ORDER BY o.id DESC");
		List<PurchaseOrder> list = new ArrayList<PurchaseOrder>();
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql.toString())) {
			for (int i = 0; i < params.size(); i++) {
				ps.setObject(i + 1, params.get(i));
			}
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					list.add(mapOrder(rs));
				}
			}
		}
		for (PurchaseOrder order : list) {
			order.setItems(listItems(order.getId()));
		}
		return list;
	}

	public PurchaseOrder findOrderById(int id) throws SQLException {
		try (Connection con = DBUtility.getConnection()) {
			PurchaseOrder order = findOrderById(con, id);
			if (order != null) {
				order.setItems(listItems(con, id));
			}
			return order;
		}
	}

	public PurchaseOrder findOrderById(Connection con, int id) throws SQLException {
		String sql = ORDER_SELECT + "WHERE o.id = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapOrder(rs);
				}
			}
		}
		return null;
	}

	public List<PurchaseOrderItem> listItems(int orderId) throws SQLException {
		try (Connection con = DBUtility.getConnection()) {
			return listItems(con, orderId);
		}
	}

	public List<PurchaseOrderItem> listItems(Connection con, int orderId) throws SQLException {
		String sql = "SELECT i.id, i.order_id, i.product_id, p.code, p.name, p.unit, i.qty, i.price, i.amount "
				+ "FROM purchase_order_item i JOIN product p ON i.product_id = p.id "
				+ "WHERE i.order_id = ? ORDER BY i.id";
		List<PurchaseOrderItem> list = new ArrayList<PurchaseOrderItem>();
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, orderId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					PurchaseOrderItem item = new PurchaseOrderItem();
					item.setId(rs.getInt("id"));
					item.setOrderId(rs.getInt("order_id"));
					item.setProductId(rs.getInt("product_id"));
					item.setProductCode(rs.getString("code"));
					item.setProductName(rs.getString("name"));
					item.setUnit(rs.getString("unit"));
					item.setQuantity(rs.getInt("qty"));
					item.setPrice(rs.getBigDecimal("price"));
					item.setAmount(rs.getBigDecimal("amount"));
					list.add(item);
				}
			}
		}
		return list;
	}

	public int insertOrder(Connection con, PurchaseOrder order, PurchaseOrderItem item) throws SQLException {
		String sql = "INSERT INTO purchase_order (order_no, supplier_id, status, total_amount, "
				+ "dept_id, created_by, assignee_id, remark) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
		int orderId = 0;
		try (PreparedStatement ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, order.getOrderNo());
			ps.setInt(2, order.getSupplierId());
			ps.setString(3, order.getStatus());
			ps.setBigDecimal(4, order.getTotalAmount());
			ps.setInt(5, order.getDepartmentId());
			ps.setInt(6, order.getCreatedBy());
			if (order.getAssigneeId() == null) {
				ps.setNull(7, java.sql.Types.INTEGER);
			} else {
				ps.setInt(7, order.getAssigneeId());
			}
			ps.setString(8, order.getRemark());
			ps.executeUpdate();
			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					orderId = rs.getInt(1);
				}
			}
		}
		if (orderId == 0) {
			return 0;
		}
		item.setOrderId(orderId);
		String itemSql = "INSERT INTO purchase_order_item (order_id, product_id, qty, price, amount) "
				+ "VALUES (?, ?, ?, ?, ?)";
		try (PreparedStatement ps = con.prepareStatement(itemSql)) {
			ps.setInt(1, orderId);
			ps.setInt(2, item.getProductId());
			ps.setInt(3, item.getQuantity());
			ps.setBigDecimal(4, item.getPrice());
			ps.setBigDecimal(5, item.getAmount());
			ps.executeUpdate();
		}
		return orderId;
	}

	public int deletePendingOrder(Connection con, int id) throws SQLException {
		String sql = "DELETE FROM purchase_order WHERE id = ? AND status = 'PENDING_RECEIPT'";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			return ps.executeUpdate();
		}
	}

	public int updateReceiveAssignee(Connection con, int id, int employeeId) throws SQLException {
		String sql = "UPDATE purchase_order SET receive_assignee_id = ? "
				+ "WHERE id = ? AND status = 'PENDING_RECEIPT'";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, employeeId);
			ps.setInt(2, id);
			return ps.executeUpdate();
		}
	}

	public int markReceived(Connection con, int id, int userId, Timestamp time) throws SQLException {
		String sql = "UPDATE purchase_order SET status = 'RECEIVED', received_by = ?, received_at = ? "
				+ "WHERE id = ? AND status = 'PENDING_RECEIPT'";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, userId);
			ps.setTimestamp(2, time);
			ps.setInt(3, id);
			return ps.executeUpdate();
		}
	}

	private boolean notBlank(String value) {
		return value != null && !value.trim().isEmpty();
	}

	private PurchaseOrder mapOrder(ResultSet rs) throws SQLException {
		PurchaseOrder o = new PurchaseOrder();
		o.setId(rs.getInt("id"));
		o.setOrderNo(rs.getString("order_no"));
		o.setSupplierId(rs.getInt("supplier_id"));
		o.setSupplierName(rs.getString("supplier_name"));
		o.setStatus(rs.getString("status"));
		o.setTotalAmount(rs.getBigDecimal("total_amount"));
		o.setDepartmentId(rs.getInt("dept_id"));
		o.setCreatedBy(rs.getInt("created_by"));
		o.setCreatedByName(rs.getString("created_by_name"));
		int assigneeId = rs.getInt("assignee_id");
		o.setAssigneeId(rs.wasNull() ? null : assigneeId);
		o.setAssigneeName(rs.getString("assignee_name"));
		int receiveAssigneeId = rs.getInt("receive_assignee_id");
		o.setReceiveAssigneeId(rs.wasNull() ? null : receiveAssigneeId);
		o.setReceiveAssigneeName(rs.getString("receive_assignee_name"));
		o.setCreatedAt(rs.getTimestamp("created_at"));
		o.setReceivedByName(rs.getString("received_by_name"));
		o.setReceivedAt(rs.getTimestamp("received_at"));
		o.setRemark(rs.getString("remark"));
		return o;
	}
}
