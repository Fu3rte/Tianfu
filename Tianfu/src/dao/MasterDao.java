package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import bean.Department;
import bean.Product;
import bean.Store;
import bean.Supplier;
import util.DBUtility;

public class MasterDao {

	public List<Department> listDepartments() throws SQLException {
		String sql = "SELECT id, code, name FROM department ORDER BY sort_no, id";
		List<Department> list = new ArrayList<Department>();
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				Department d = new Department();
				d.setId(rs.getInt("id"));
				d.setCode(rs.getString("code"));
				d.setName(rs.getString("name"));
				list.add(d);
			}
		}
		return list;
	}

	public Department findDepartmentById(int id) throws SQLException {
		String sql = "SELECT id, code, name FROM department WHERE id = ?";
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					Department d = new Department();
					d.setId(rs.getInt("id"));
					d.setCode(rs.getString("code"));
					d.setName(rs.getString("name"));
					return d;
				}
			}
		}
		return null;
	}

	public Department findDepartmentByCode(String code) throws SQLException {
		String sql = "SELECT id, code, name FROM department WHERE code = ?";
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, code);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					Department d = new Department();
					d.setId(rs.getInt("id"));
					d.setCode(rs.getString("code"));
					d.setName(rs.getString("name"));
					return d;
				}
			}
		}
		return null;
	}

	public List<Supplier> listSuppliers(String name, String contact, String phone, String address,
			String status) throws SQLException {
		StringBuilder sql = new StringBuilder("SELECT id, name, contact, phone, address, status, created_at FROM supplier WHERE 1 = 1 ");
		List<Object> params = new ArrayList<Object>();
		appendLike(sql, params, "name", name);
		appendLike(sql, params, "contact", contact);
		appendLike(sql, params, "phone", phone);
		appendLike(sql, params, "address", address);
		if (notBlank(status)) {
			sql.append("AND status = ? ");
			params.add(status);
		}
		sql.append("ORDER BY id DESC");
		List<Supplier> list = new ArrayList<Supplier>();
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql.toString())) {
			for (int i = 0; i < params.size(); i++) {
				ps.setObject(i + 1, params.get(i));
			}
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					list.add(mapSupplier(rs));
				}
			}
		}
		return list;
	}

	public Supplier findSupplierById(int id) throws SQLException {
		String sql = "SELECT id, name, contact, phone, address, status, created_at FROM supplier WHERE id = ?";
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapSupplier(rs);
				}
			}
		}
		return null;
	}

	public List<Supplier> listActiveSuppliers() throws SQLException {
		String sql = "SELECT id, name, contact, phone, address, status, created_at FROM supplier "
				+ "WHERE status = 'ACTIVE' ORDER BY name";
		List<Supplier> list = new ArrayList<Supplier>();
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				list.add(mapSupplier(rs));
			}
		}
		return list;
	}

	public void insertSupplier(Connection con, Supplier s) throws SQLException {
		String sql = "INSERT INTO supplier (name, contact, phone, address, status) VALUES (?, ?, ?, ?, ?)";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, s.getName());
			ps.setString(2, s.getContact());
			ps.setString(3, s.getPhone());
			ps.setString(4, s.getAddress());
			ps.setString(5, s.getStatus());
			ps.executeUpdate();
		}
	}

	public void updateSupplier(Connection con, Supplier s) throws SQLException {
		String sql = "UPDATE supplier SET name = ?, contact = ?, phone = ?, address = ? WHERE id = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, s.getName());
			ps.setString(2, s.getContact());
			ps.setString(3, s.getPhone());
			ps.setString(4, s.getAddress());
			ps.setInt(5, s.getId());
			ps.executeUpdate();
		}
	}

	public void updateSupplierStatus(int id, String status) throws SQLException {
		String sql = "UPDATE supplier SET status = ? WHERE id = ?";
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, status);
			ps.setInt(2, id);
			ps.executeUpdate();
		}
	}

	public List<Product> listProducts(String code, String name, String category, String unit,
			BigDecimal purchasePrice, BigDecimal salePrice, String status) throws SQLException {
		StringBuilder sql = new StringBuilder("SELECT id, code, name, category, unit, purchase_price, sale_price, status, created_at FROM product WHERE 1 = 1 ");
		List<Object> params = new ArrayList<Object>();
		appendLike(sql, params, "code", code);
		appendLike(sql, params, "name", name);
		if (notBlank(category)) {
			sql.append("AND category = ? ");
			params.add(category);
		}
		appendLike(sql, params, "unit", unit);
		if (purchasePrice != null) {
			sql.append("AND purchase_price = ? ");
			params.add(purchasePrice);
		}
		if (salePrice != null) {
			sql.append("AND sale_price = ? ");
			params.add(salePrice);
		}
		if (notBlank(status)) {
			sql.append("AND status = ? ");
			params.add(status);
		}
		sql.append("ORDER BY id DESC");
		List<Product> list = new ArrayList<Product>();
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql.toString())) {
			for (int i = 0; i < params.size(); i++) {
				ps.setObject(i + 1, params.get(i));
			}
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					list.add(mapProduct(rs));
				}
			}
		}
		return list;
	}

	public Product findProductById(int id) throws SQLException {
		String sql = "SELECT id, code, name, category, unit, purchase_price, sale_price, status, created_at FROM product WHERE id = ?";
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapProduct(rs);
				}
			}
		}
		return null;
	}

	public boolean productNameExists(Connection con, String name, int excludeId) throws SQLException {
		String sql = "SELECT 1 FROM product WHERE name = ? AND id <> ? LIMIT 1";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, name);
			ps.setInt(2, excludeId);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}

	public List<Product> listActiveProducts() throws SQLException {
		String sql = "SELECT id, code, name, category, unit, purchase_price, sale_price, status, created_at "
				+ "FROM product WHERE status = 'ACTIVE' ORDER BY name";
		List<Product> list = new ArrayList<Product>();
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				list.add(mapProduct(rs));
			}
		}
		return list;
	}

	public int insertProduct(Connection con, Product p) throws SQLException {
		String sql = "INSERT INTO product (code, name, category, unit, purchase_price, sale_price, status) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?)";
		try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, p.getCode());
			ps.setString(2, p.getName());
			ps.setString(3, p.getCategory());
			ps.setString(4, p.getUnit());
			ps.setBigDecimal(5, p.getPurchasePrice());
			ps.setBigDecimal(6, p.getSalePrice());
			ps.setString(7, p.getStatus());
			ps.executeUpdate();
			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		}
		return 0;
	}

	public void updateProductCode(Connection con, int id, String code) throws SQLException {
		String sql = "UPDATE product SET code = ? WHERE id = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, code);
			ps.setInt(2, id);
			ps.executeUpdate();
		}
	}

	public void updateProduct(Connection con, Product p) throws SQLException {
		String sql = "UPDATE product SET name = ?, category = ?, unit = ?, purchase_price = ?, sale_price = ?, status = ? WHERE id = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, p.getName());
			ps.setString(2, p.getCategory());
			ps.setString(3, p.getUnit());
			ps.setBigDecimal(4, p.getPurchasePrice());
			ps.setBigDecimal(5, p.getSalePrice());
			ps.setString(6, p.getStatus());
			ps.setInt(7, p.getId());
			ps.executeUpdate();
		}
	}

	public void updateProductStatus(int id, String status) throws SQLException {
		String sql = "UPDATE product SET status = ? WHERE id = ?";
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, status);
			ps.setInt(2, id);
			ps.executeUpdate();
		}
	}

	public List<Store> listStores(String code, String name, String region, String address,
			String contact, String phone, String status) throws SQLException {
		StringBuilder sql = new StringBuilder("SELECT id, code, name, region, address, contact, phone, status, created_at FROM store WHERE 1 = 1 ");
		List<Object> params = new ArrayList<Object>();
		appendLike(sql, params, "code", code);
		appendLike(sql, params, "name", name);
		appendLike(sql, params, "region", region);
		appendLike(sql, params, "address", address);
		appendLike(sql, params, "contact", contact);
		appendLike(sql, params, "phone", phone);
		if (notBlank(status)) {
			sql.append("AND status = ? ");
			params.add(status);
		}
		sql.append("ORDER BY id DESC");
		List<Store> list = new ArrayList<Store>();
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql.toString())) {
			for (int i = 0; i < params.size(); i++) {
				ps.setObject(i + 1, params.get(i));
			}
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					list.add(mapStore(rs));
				}
			}
		}
		return list;
	}

	public Store findStoreById(int id) throws SQLException {
		String sql = "SELECT id, code, name, region, address, contact, phone, status, created_at FROM store WHERE id = ?";
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapStore(rs);
				}
			}
		}
		return null;
	}

	public List<Store> listActiveStores() throws SQLException {
		String sql = "SELECT id, code, name, region, address, contact, phone, status, created_at "
				+ "FROM store WHERE status = 'ACTIVE' ORDER BY name";
		List<Store> list = new ArrayList<Store>();
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				list.add(mapStore(rs));
			}
		}
		return list;
	}

	public String nextStoreCode(Connection con) throws SQLException {
		String sql = "SELECT CONCAT('S', LPAD(COALESCE(MAX(id), 0) + 1, 4, '0')) FROM store";
		try (PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			if (rs.next()) {
				return rs.getString(1);
			}
		}
		return "S0001";
	}

	private void appendLike(StringBuilder sql, List<Object> params, String column, String value) {
		if (value != null && !value.trim().isEmpty()) {
			sql.append("AND ").append(column).append(" LIKE ? ");
			params.add("%" + value.trim() + "%");
		}
	}

	private boolean notBlank(String value) {
		return value != null && !value.trim().isEmpty();
	}

	public void insertStore(Connection con, Store s) throws SQLException {
		String sql = "INSERT INTO store (code, name, region, address, contact, phone, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, s.getCode());
			ps.setString(2, s.getName());
			ps.setString(3, s.getRegion());
			ps.setString(4, s.getAddress());
			ps.setString(5, s.getContact());
			ps.setString(6, s.getPhone());
			ps.setString(7, s.getStatus());
			ps.executeUpdate();
		}
	}

	public void updateStore(Connection con, Store s) throws SQLException {
		String sql = "UPDATE store SET name = ?, region = ?, address = ?, contact = ?, phone = ? WHERE id = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, s.getName());
			ps.setString(2, s.getRegion());
			ps.setString(3, s.getAddress());
			ps.setString(4, s.getContact());
			ps.setString(5, s.getPhone());
			ps.setInt(6, s.getId());
			ps.executeUpdate();
		}
	}

	public void updateStoreStatus(int id, String status) throws SQLException {
		String sql = "UPDATE store SET status = ? WHERE id = ?";
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, status);
			ps.setInt(2, id);
			ps.executeUpdate();
		}
	}

	private Supplier mapSupplier(ResultSet rs) throws SQLException {
		Supplier s = new Supplier();
		s.setId(rs.getInt("id"));
		s.setName(rs.getString("name"));
		s.setContact(rs.getString("contact"));
		s.setPhone(rs.getString("phone"));
		s.setAddress(rs.getString("address"));
		s.setStatus(rs.getString("status"));
		s.setCreatedAt(rs.getTimestamp("created_at"));
		return s;
	}

	private Product mapProduct(ResultSet rs) throws SQLException {
		Product p = new Product();
		p.setId(rs.getInt("id"));
		p.setCode(rs.getString("code"));
		p.setName(rs.getString("name"));
		p.setCategory(rs.getString("category"));
		p.setUnit(rs.getString("unit"));
		p.setPurchasePrice(rs.getBigDecimal("purchase_price"));
		p.setSalePrice(rs.getBigDecimal("sale_price"));
		p.setStatus(rs.getString("status"));
		p.setCreatedAt(rs.getTimestamp("created_at"));
		return p;
	}

	private Store mapStore(ResultSet rs) throws SQLException {
		Store s = new Store();
		s.setId(rs.getInt("id"));
		s.setCode(rs.getString("code"));
		s.setName(rs.getString("name"));
		s.setRegion(rs.getString("region"));
		s.setAddress(rs.getString("address"));
		s.setContact(rs.getString("contact"));
		s.setPhone(rs.getString("phone"));
		s.setStatus(rs.getString("status"));
		s.setCreatedAt(rs.getTimestamp("created_at"));
		return s;
	}

}
