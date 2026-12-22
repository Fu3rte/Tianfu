package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import bean.SalesOrder;
import bean.SalesOrderItem;
import util.DBUtility;

public class SalesDao {

	private static final String ORDER_SELECT = "SELECT o.id, o.order_no, o.store_id, s.name store_name, "
			+ "o.status, o.total_amount, o.total_cost, o.dept_id, "
			+ "o.created_by, cb.name created_by_name, o.assignee_id, ab.name assignee_name, "
			+ "o.ship_assignee_id, sa.name ship_assignee_name, "
			+ "o.created_at, sb.name shipped_by_name, o.shipped_at, o.remark "
			+ "FROM sales_order o "
			+ "JOIN store s ON o.store_id = s.id "
			+ "JOIN employee cb ON o.created_by = cb.id "
			+ "LEFT JOIN employee ab ON o.assignee_id = ab.id "
			+ "LEFT JOIN employee sa ON o.ship_assignee_id = sa.id "
			+ "LEFT JOIN employee sb ON o.shipped_by = sb.id ";

	public List<SalesOrder> listOrders(String orderNo, String remark, Integer storeId, Integer productId,
			Integer qty, java.math.BigDecimal amount, String status, Integer creatorId, Integer assigneeId,
			Integer shipAssigneeId, String shippedDate, Integer scopeDepartmentId, Integer scopeEmployeeId,
			Integer scopeShipEmployeeId) throws SQLException {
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
		if (storeId != null) {
			sql.append("AND o.store_id = ? ");
			params.add(storeId);
		}
		if (productId != null) {
			sql.append("AND o.id IN (SELECT order_id FROM sales_order_item WHERE product_id = ?) ");
			params.add(productId);
		}
		if (qty != null) {
			sql.append("AND o.id IN (SELECT order_id FROM sales_order_item GROUP BY order_id HAVING SUM(qty) = ?) ");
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
		if (shipAssigneeId != null) {
			sql.append("AND o.ship_assignee_id = ? ");
			params.add(shipAssigneeId);
		}
		if (notBlank(shippedDate)) {
			sql.append("AND DATE(o.shipped_at) = ? ");
			params.add(shippedDate);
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
		if (scopeShipEmployeeId != null) {
			sql.append("AND o.ship_assignee_id = ? ");
			params.add(scopeShipEmployeeId);
		}
		sql.append("ORDER BY o.id DESC");
		List<SalesOrder> list = new ArrayList<SalesOrder>();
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
		for (SalesOrder order : list) {
			order.setItems(listItems(order.getId()));
		}
		return list;
	}

	public SalesOrder findOrderById(int id) throws SQLException {
		try (Connection con = DBUtility.getConnection()) {
			SalesOrder order = findOrderById(con, id);
			if (order != null) {
				order.setItems(listItems(con, id));
			}
			return order;
		}
	}

	public SalesOrder findOrderById(Connection con, int id) throws SQLException {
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

	public List<SalesOrderItem> listItems(int orderId) throws SQLException {
		try (Connection con = DBUtility.getConnection()) {
			return listItems(con, orderId);
		}
	}

	public List<SalesOrderItem> listItems(Connection con, int orderId) throws SQLException {
		String sql = "SELECT i.id, i.order_id, i.product_id, p.code, p.name, p.unit, i.qty, i.price, i.amount "
				+ "FROM sales_order_item i JOIN product p ON i.product_id = p.id "
				+ "WHERE i.order_id = ? ORDER BY i.id";
		List<SalesOrderItem> list = new ArrayList<SalesOrderItem>();
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, orderId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					SalesOrderItem item = new SalesOrderItem();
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

	public int insertOrder(Connection con, SalesOrder order, SalesOrderItem item) throws SQLException {
		String sql = "INSERT INTO sales_order (order_no, store_id, status, total_amount, total_cost, "
				+ "dept_id, created_by, assignee_id, remark) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
		int orderId = 0;
		try (PreparedStatement ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, order.getOrderNo());
			ps.setInt(2, order.getStoreId());
			ps.setString(3, order.getStatus());
			ps.setBigDecimal(4, order.getTotalAmount());
			ps.setBigDecimal(5, order.getTotalCost());
			ps.setInt(6, order.getDepartmentId());
			ps.setInt(7, order.getCreatedBy());
			if (order.getAssigneeId() == null) {
				ps.setNull(8, java.sql.Types.INTEGER);
			} else {
				ps.setInt(8, order.getAssigneeId());
			}
			ps.setString(9, order.getRemark());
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
		String itemSql = "INSERT INTO sales_order_item (order_id, product_id, qty, price, amount) "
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
		String sql = "DELETE FROM sales_order WHERE id = ? AND status = 'PENDING_SHIP'";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			return ps.executeUpdate();
		}
	}

	public int updateShipAssignee(Connection con, int id, int employeeId) throws SQLException {
		String sql = "UPDATE sales_order SET ship_assignee_id = ? "
				+ "WHERE id = ? AND status = 'PENDING_SHIP'";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, employeeId);
			ps.setInt(2, id);
			return ps.executeUpdate();
		}
	}

	public int markShipped(Connection con, int id, int userId, Timestamp time) throws SQLException {
		String sql = "UPDATE sales_order SET status = 'SHIPPED', shipped_by = ?, shipped_at = ? "
				+ "WHERE id = ? AND status = 'PENDING_SHIP'";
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

	private SalesOrder mapOrder(ResultSet rs) throws SQLException {
		SalesOrder o = new SalesOrder();
		o.setId(rs.getInt("id"));
		o.setOrderNo(rs.getString("order_no"));
		o.setStoreId(rs.getInt("store_id"));
		o.setStoreName(rs.getString("store_name"));
		o.setStatus(rs.getString("status"));
		o.setTotalAmount(rs.getBigDecimal("total_amount"));
		o.setTotalCost(rs.getBigDecimal("total_cost"));
		o.setDepartmentId(rs.getInt("dept_id"));
		o.setCreatedBy(rs.getInt("created_by"));
		o.setCreatedByName(rs.getString("created_by_name"));
		int assigneeId = rs.getInt("assignee_id");
		o.setAssigneeId(rs.wasNull() ? null : assigneeId);
		o.setAssigneeName(rs.getString("assignee_name"));
		int shipAssigneeId = rs.getInt("ship_assignee_id");
		o.setShipAssigneeId(rs.wasNull() ? null : shipAssigneeId);
		o.setShipAssigneeName(rs.getString("ship_assignee_name"));
		o.setCreatedAt(rs.getTimestamp("created_at"));
		o.setShippedByName(rs.getString("shipped_by_name"));
		o.setShippedAt(rs.getTimestamp("shipped_at"));
		o.setRemark(rs.getString("remark"));
		return o;
	}
}
