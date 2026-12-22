package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import bean.Inventory;
import util.DBUtility;

public class InventoryDao {

	private static final ConcurrentHashMap<Integer, ReentrantLock> productLocks = new ConcurrentHashMap<Integer, ReentrantLock>();

	private ReentrantLock productLock(int productId) {
		return productLocks.computeIfAbsent(Integer.valueOf(productId), key -> new ReentrantLock());
	}

	public void increase(Connection con, int productId, int quantity) throws SQLException {
		ReentrantLock lock = productLock(productId);
		lock.lock();
		try {
			if (exists(con, productId)) {
				int before = getQuantity(con, productId);
				updateQuantity(con, productId, before + quantity);
			} else {
				insertInventory(con, productId, quantity);
			}
		} finally {
			lock.unlock();
		}
	}

	public boolean decrease(Connection con, int productId, int quantity) throws SQLException {
		ReentrantLock lock = productLock(productId);
		lock.lock();
		try {
			if (!exists(con, productId)) {
				return false;
			}
			int before = getQuantity(con, productId);
			if (before < quantity) {
				return false;
			}
			updateQuantity(con, productId, before - quantity);
			return true;
		} finally {
			lock.unlock();
		}
	}

	public List<Inventory> listInventory(String code, String name, String category, String unit,
			Integer qty, java.math.BigDecimal purchasePrice, java.math.BigDecimal amount)
			throws SQLException {
		StringBuilder sql = new StringBuilder("SELECT i.id, i.product_id, p.code product_code, p.name product_name, "
				+ "p.category, p.unit, i.qty, p.purchase_price, p.sale_price "
				+ "FROM inventory i JOIN product p ON i.product_id = p.id WHERE 1 = 1 ");
		List<Object> params = new ArrayList<Object>();
		if (notBlank(code)) {
			sql.append("AND p.code LIKE ? ");
			params.add("%" + code.trim() + "%");
		}
		if (notBlank(name)) {
			sql.append("AND p.name LIKE ? ");
			params.add("%" + name.trim() + "%");
		}
		if (notBlank(category)) {
			sql.append("AND p.category = ? ");
			params.add(category);
		}
		if (notBlank(unit)) {
			sql.append("AND p.unit = ? ");
			params.add(unit);
		}
		if (qty != null) {
			sql.append("AND i.qty = ? ");
			params.add(qty);
		}
		if (purchasePrice != null) {
			sql.append("AND p.purchase_price = ? ");
			params.add(purchasePrice);
		}
		if (amount != null) {
			sql.append("AND (i.qty * p.purchase_price) = ? ");
			params.add(amount);
		}
		sql.append("ORDER BY p.id");
		List<Inventory> list = new ArrayList<Inventory>();
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql.toString())) {
			for (int i = 0; i < params.size(); i++) {
				ps.setObject(i + 1, params.get(i));
			}
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					list.add(mapInventory(rs));
				}
			}
		}
		return list;
	}

	private boolean notBlank(String value) {
		return value != null && !value.trim().isEmpty();
	}

	public int getQuantity(Connection con, int productId) throws SQLException {		String sql = "SELECT qty FROM inventory WHERE product_id = ? FOR UPDATE";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, productId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getInt("qty");
				}
			}
		}
		return 0;
	}

	public boolean exists(Connection con, int productId) throws SQLException {
		String sql = "SELECT 1 FROM inventory WHERE product_id = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, productId);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}

	public void insertInventory(Connection con, int productId, int quantity) throws SQLException {
		String sql = "INSERT INTO inventory (product_id, qty) VALUES (?, ?)";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, productId);
			ps.setInt(2, quantity);
			ps.executeUpdate();
		}
	}

	public void updateQuantity(Connection con, int productId, int quantity) throws SQLException {
		String sql = "UPDATE inventory SET qty = ? WHERE product_id = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, quantity);
			ps.setInt(2, productId);
			ps.executeUpdate();
		}
	}

	private Inventory mapInventory(ResultSet rs) throws SQLException {
		Inventory i = new Inventory();
		i.setId(rs.getInt("id"));
		i.setProductId(rs.getInt("product_id"));
		i.setProductCode(rs.getString("product_code"));
		i.setProductName(rs.getString("product_name"));
		i.setCategory(rs.getString("category"));
		i.setUnit(rs.getString("unit"));
		i.setQuantity(rs.getInt("qty"));
		i.setPurchasePrice(rs.getBigDecimal("purchase_price"));
		i.setSalePrice(rs.getBigDecimal("sale_price"));
		return i;
	}
}
