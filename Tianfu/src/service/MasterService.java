package service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import bean.Department;
import bean.Product;
import bean.Store;
import bean.Supplier;
import bean.User;
import dao.MasterDao;
import util.DBUtility;

public class MasterService {

	private static final Object STORE_CODE_LOCK = new Object();
	private static final Object IMPORT_LOCK = new Object();
	private static final ConcurrentHashMap<String, ReentrantLock> entityLocks = new ConcurrentHashMap<String, ReentrantLock>();
	private final MasterDao masterDao = new MasterDao();

	MasterService() {
	}

	private ReentrantLock entityLock(String key) {
		return entityLocks.computeIfAbsent(key, k -> new ReentrantLock());
	}

	@FunctionalInterface
	private interface TxBody {
		void run(Connection con) throws SQLException, BusinessException;
	}

	@FunctionalInterface
	private interface ImportBody {
		int run(Connection con) throws SQLException, BusinessException;
	}

	private int inImportLock(String duplicateMessage, String sqlFailMessage, ImportBody body)
			throws BusinessException {
		synchronized (IMPORT_LOCK) {
			Connection con = null;
			try {
				con = DBUtility.getConnection();
				con.setAutoCommit(false);
				int count = body.run(con);
				con.commit();
				return count;
			} catch (SQLException ex) {
				if (con != null) {
					try {
						con.rollback();
					} catch (SQLException ignored) {
					}
				}
				if (ex.getErrorCode() == 1062) {
					throw new BusinessException(duplicateMessage);
				}
				throw new BusinessException(sqlFailMessage);
			} catch (BusinessException ex) {
				if (con != null) {
					try {
						con.rollback();
					} catch (SQLException ignored) {
					}
				}
				throw ex;
			} finally {
				if (con != null) {
					try {
						con.close();
					} catch (SQLException ignored) {
					}
				}
			}
		}
	}

	@FunctionalInterface
	private interface NoTxBody {
		void run() throws SQLException;
	}

	private void inEntityLockNoTx(String key, String failMessage, NoTxBody body)
			throws BusinessException {
		ReentrantLock lock = entityLock(key);
		lock.lock();
		try {
			body.run();
		} catch (SQLException e) {
			throw new BusinessException(failMessage);
		} finally {
			lock.unlock();
		}
	}

	private void inEntityLock(String key, String duplicateField, String duplicateMessage,
			String failMessage, TxBody body) throws BusinessException {
		ReentrantLock lock = entityLock(key);
		lock.lock();
		try {
			Connection con = DBUtility.getConnection();
			try {
				con.setAutoCommit(false);
				body.run(con);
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
			if (e.getErrorCode() == 1062) {
				throw new BusinessException(duplicateField, duplicateMessage);
			}
			throw new BusinessException(failMessage);
		} finally {
			lock.unlock();
		}
	}

	public List<Department> listDepartments() throws BusinessException {
		try {
			return masterDao.listDepartments();
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public List<Department> listVisibleDepartments(User operator) throws BusinessException {
		List<Department> all = listDepartments();
		if (operator.isBoss()) {
			return all;
		}
		List<Department> result = new ArrayList<Department>();
		for (Department d : all) {
			if ("GM".equals(d.getCode())) {
				continue;
			}
			if (operator.isHrManager() || d.getId() == operator.getDepartmentId()) {
				result.add(d);
			}
		}
		return result;
	}

	public List<Supplier> listSuppliers(String name, String contact, String phone, String address,
			String status) throws BusinessException {
		try {
			return masterDao.listSuppliers(name, contact, phone, address, status);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public Supplier findSupplier(int id) throws BusinessException {
		try {
			return masterDao.findSupplierById(id);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public List<Supplier> listActiveSuppliers() throws BusinessException {
		try {
			return masterDao.listActiveSuppliers();
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public void saveSupplier(User operator, Supplier supplier) throws BusinessException {
		if (!operator.canManageSuppliers()) {
			throw new BusinessException("没有维护供应商的权限");
		}
		validateSupplier(supplier);
		inEntityLock("SUP:" + (supplier.getId() > 0 ? supplier.getId() : "NEW"), "name",
				"供应商名称已存在", "保存供应商失败，请稍后重试", con -> {
					if (supplier.getId() > 0) {
						masterDao.updateSupplier(con, supplier);
					} else {
						supplier.setStatus("ACTIVE");
						masterDao.insertSupplier(con, supplier);
					}
				});
	}

	public void disableSupplier(User operator, int id) throws BusinessException {
		if (!operator.canManageSuppliers()) {
			throw new BusinessException("没有维护供应商的权限");
		}
		inEntityLockNoTx("SUP:" + id, "停用供应商失败", () -> masterDao.updateSupplierStatus(id, "DISABLED"));
	}

	public int importSuppliers(User operator, List<Supplier> suppliers) throws BusinessException {
		if (!operator.canImportMasterData()) {
			throw new BusinessException("没有导入供应商的权限");
		}
		return inImportLock("导入供应商失败，请检查名称是否重复", "导入供应商失败，请检查名称是否重复", con -> {
			int count = 0;
			for (Supplier s : suppliers) {
				validateSupplier(s);
				s.setStatus("ACTIVE");
				masterDao.insertSupplier(con, s);
				count++;
			}
			return count;
		});
	}

	public List<Product> listProducts(String code, String name, String category, String unit,
			BigDecimal purchasePrice, BigDecimal salePrice, String status) throws BusinessException {
		try {
			return masterDao.listProducts(code, name, category, unit, purchasePrice, salePrice, status);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public Product findProduct(int id) throws BusinessException {
		try {
			return masterDao.findProductById(id);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public List<Product> listActiveProducts() throws BusinessException {
		try {
			return masterDao.listActiveProducts();
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public void saveProduct(User operator, Product product) throws BusinessException {
		if (!operator.canManageProducts()) {
			throw new BusinessException("没有维护商品的权限");
		}
		validateProduct(product);
		inEntityLock("PRO:" + (product.getId() > 0 ? product.getId() : "NEW"), "name",
				"商品名称已存在", "保存商品失败，请稍后重试", con -> {
					if (masterDao.productNameExists(con, product.getName(), product.getId())) {
						throw new BusinessException("name", "商品名称已存在");
					}
					if (product.getId() > 0) {
						masterDao.updateProduct(con, product);
					} else {
						product.setStatus("ACTIVE");
						product.setCode(null);
						int id = masterDao.insertProduct(con, product);
						masterDao.updateProductCode(con, id, String.format("P%04d", id));
					}
				});
	}

	public void disableProduct(User operator, int id) throws BusinessException {
		if (!operator.canManageProducts()) {
			throw new BusinessException("没有维护商品的权限");
		}
		inEntityLockNoTx("PRO:" + id, "停用商品失败", () -> masterDao.updateProductStatus(id, "DISABLED"));
	}

	public int importProducts(User operator, List<Product> products) throws BusinessException {
		if (!operator.canImportMasterData()) {
			throw new BusinessException("没有导入商品的权限");
		}
		return inImportLock("导入商品失败，商品名称重复或已存在", "导入商品失败，请检查商品数据", con -> {
			int count = 0;
			Set<String> importedNames = new HashSet<String>();
			int index = 0;
			for (Product p : products) {
				index++;
				validateProduct(p);
				String nameKey = p.getName().toLowerCase(Locale.ROOT);
				if (!importedNames.add(nameKey) || masterDao.productNameExists(con, p.getName(), 0)) {
					throw new BusinessException("第" + index + "条商品名称重复或已存在");
				}
				p.setStatus("ACTIVE");
				p.setCode(null);
				int id = masterDao.insertProduct(con, p);
				masterDao.updateProductCode(con, id, String.format("P%04d", id));
				count++;
			}
			return count;
		});
	}

	public int importProductsTxt(User operator, InputStream in) throws BusinessException {
		if (!operator.canImportMasterData()) {
			throw new BusinessException("没有导入商品的权限");
		}
		List<Product> list = new ArrayList<Product>();
		try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(in, StandardCharsets.UTF_8))) {
			String line;
			boolean firstLine = true;
			int row = 0;
			while ((line = reader.readLine()) != null) {
				if (firstLine) {
					line = stripBom(line);
					firstLine = false;
				}
				if (line.trim().isEmpty()) {
					continue;
				}
				row++;
				String[] fields = line.split("\t", -1);
				if (fields.length < 5) {
					throw new BusinessException("第" + row + "行数据列数不足");
				}
				Product p = new Product();
				p.setName(fields[0].trim());
				p.setCategory(fields[1].trim());
				p.setUnit(fields[2].trim());
				p.setPurchasePrice(parseTxtPrice(fields[3], "第" + row + "行采购价"));
				p.setSalePrice(parseTxtPrice(fields[4], "第" + row + "行零售价"));
				p.setStatus("ACTIVE");
				if (!Arrays.asList(Product.CATEGORIES).contains(p.getCategory())) {
					throw new BusinessException("第" + row + "行商品分类不正确");
				}
				list.add(p);
			}
		} catch (IOException e) {
			throw new BusinessException("TXT文件读取失败，请检查文件编码");
		}
		if (list.isEmpty()) {
			throw new BusinessException("TXT文件没有数据");
		}
		return importProducts(operator, list);
	}

	public int importSuppliersTxt(User operator, InputStream in) throws BusinessException {
		if (!operator.canImportMasterData()) {
			throw new BusinessException("没有导入供应商的权限");
		}
		List<Supplier> list = new ArrayList<Supplier>();
		try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(in, StandardCharsets.UTF_8))) {
			String line;
			boolean firstLine = true;
			int row = 0;
			while ((line = reader.readLine()) != null) {
				if (firstLine) {
					line = stripBom(line);
					firstLine = false;
				}
				if (line.trim().isEmpty()) {
					continue;
				}
				row++;
				String[] fields = line.split("\t", -1);
				if (fields.length < 1 || fields[0].trim().isEmpty()) {
					throw new BusinessException("第" + row + "行缺少供应商名称");
				}
				Supplier s = new Supplier();
				s.setName(fields[0].trim());
				s.setContact(fields.length > 1 ? fields[1].trim() : "");
				s.setPhone(fields.length > 2 ? fields[2].trim() : "");
				s.setAddress(fields.length > 3 ? fields[3].trim() : "");
				list.add(s);
			}
		} catch (IOException e) {
			throw new BusinessException("TXT文件读取失败，请检查文件编码");
		}
		if (list.isEmpty()) {
			throw new BusinessException("TXT文件没有数据");
		}
		return importSuppliers(operator, list);
	}

	public List<Store> listStores(String code, String name, String region, String address,
			String contact, String phone, String status) throws BusinessException {
		try {
			return masterDao.listStores(code, name, region, address, contact, phone, status);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public Store findStore(int id) throws BusinessException {
		try {
			return masterDao.findStoreById(id);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public List<Store> listActiveStores() throws BusinessException {
		try {
			return masterDao.listActiveStores();
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public void saveStore(User operator, Store store) throws BusinessException {
		if (!operator.canManageStores()) {
			throw new BusinessException("没有维护门店的权限");
		}
		validateStore(store);
		inEntityLock("STO:" + (store.getId() > 0 ? store.getId() : "NEW"), "name",
				"门店名称已存在", "保存门店失败，请稍后重试", con -> {
					if (store.getId() > 0) {
						masterDao.updateStore(con, store);
					} else {
						store.setStatus("ACTIVE");
						synchronized (STORE_CODE_LOCK) {
							store.setCode(masterDao.nextStoreCode(con));
							masterDao.insertStore(con, store);
						}
					}
				});
	}

	public void disableStore(User operator, int id) throws BusinessException {
		if (!operator.canManageStores()) {
			throw new BusinessException("没有维护门店的权限");
		}
		inEntityLockNoTx("STO:" + id, "停用门店失败", () -> masterDao.updateStoreStatus(id, "DISABLED"));
	}

	public BigDecimal parsePrice(String value, String label) throws BusinessException {
		return parseTxtPrice(value, label);
	}

	private BigDecimal parseTxtPrice(String value, String label) throws BusinessException {
		try {
			BigDecimal bd = new BigDecimal(value == null ? "" : value.trim());
			if (bd.compareTo(BigDecimal.ZERO) < 0) {
				throw new BusinessException(label + "不能小于0");
			}
			if (bd.scale() > 2) {
				throw new BusinessException(label + "最多两位小数");
			}
			return bd;
		} catch (NumberFormatException e) {
			throw new BusinessException(label + "格式不正确");
		}
	}

	private String stripBom(String line) {
		if (line != null && !line.isEmpty() && line.charAt(0) == '\uFEFF') {
			return line.substring(1);
		}
		return line;
	}

	private void validateSupplier(Supplier s) throws BusinessException {
		if (s.getName() == null || s.getName().trim().isEmpty() || s.getName().trim().length() > 100) {
			throw new BusinessException("name", "供应商名称不能为空且不能超过100个字符");
		}
		if (s.getPhone() != null && s.getPhone().trim().length() > 20) {
			throw new BusinessException("phone", "联系电话不能超过20个字符");
		}
		s.setName(s.getName().trim());
		s.setContact(s.getContact() == null ? "" : s.getContact().trim());
		s.setPhone(s.getPhone() == null ? "" : s.getPhone().trim());
		s.setAddress(s.getAddress() == null ? "" : s.getAddress().trim());
	}

	private void validateProduct(Product p) throws BusinessException {
		if (p.getName() == null || p.getName().trim().isEmpty() || p.getName().trim().length() > 100) {
			throw new BusinessException("name", "商品名称不能为空且不能超过100个字符");
		}
		if (p.getCategory() == null || !Arrays.asList(Product.CATEGORIES).contains(p.getCategory())) {
			throw new BusinessException("category", "商品分类不正确");
		}
		if (p.getUnit() == null || p.getUnit().trim().isEmpty()) {
			throw new BusinessException("unit", "商品单位不能为空");
		}
		if (p.getPurchasePrice() == null || p.getPurchasePrice().compareTo(BigDecimal.ZERO) < 0) {
			throw new BusinessException("purchasePrice", "采购价不能小于0");
		}
		if (p.getSalePrice() == null || p.getSalePrice().compareTo(BigDecimal.ZERO) < 0) {
			throw new BusinessException("salePrice", "零售价不能小于0");
		}
		p.setName(p.getName().trim());
		p.setUnit(p.getUnit().trim());
	}

	private void validateStore(Store s) throws BusinessException {
		if (s.getName() == null || s.getName().trim().isEmpty() || s.getName().trim().length() > 100) {
			throw new BusinessException("name", "门店名称不能为空且不能超过100个字符");
		}
		if (s.getRegion() == null || s.getRegion().trim().isEmpty() || s.getRegion().trim().length() > 50) {
			throw new BusinessException("region", "区域不能为空且不能超过50个字符");
		}
		if (s.getAddress() == null || s.getAddress().trim().isEmpty() || s.getAddress().trim().length() > 200) {
			throw new BusinessException("address", "地址不能为空且不能超过200个字符");
		}
		if (s.getContact() == null || s.getContact().trim().isEmpty() || s.getContact().trim().length() > 50) {
			throw new BusinessException("contact", "联系人不能为空且不能超过50个字符");
		}
		if (s.getPhone() == null || s.getPhone().trim().isEmpty() || s.getPhone().trim().length() > 20) {
			throw new BusinessException("phone", "联系电话不能为空且不能超过20个字符");
		}
		s.setName(s.getName().trim());
		s.setRegion(s.getRegion().trim());
		s.setAddress(s.getAddress().trim());
		s.setContact(s.getContact().trim());
		s.setPhone(s.getPhone().trim());
	}
}
