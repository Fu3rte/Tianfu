package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import bean.Inventory;
import bean.User;
import dao.InventoryDao;
public class InventoryService {

	private final InventoryDao inventoryDao = new InventoryDao();

	InventoryService() {
	}

	public List<Inventory> listInventory(User operator, String code, String name, String category,
			String unit, Integer qty, java.math.BigDecimal purchasePrice, java.math.BigDecimal amount)
			throws BusinessException {
		if (!operator.canViewInventory()) {
			throw new BusinessException("没有查看库存的权限");
		}
		try {
			return inventoryDao.listInventory(code, name, category, unit, qty, purchasePrice, amount);
		} catch (SQLException e) {
			throw new BusinessException("数据库访问失败，请稍后重试");
		}
	}

	public void increase(Connection con, int productId, int quantity) throws BusinessException {
		try {
			inventoryDao.increase(con, productId, quantity);
		} catch (SQLException e) {
			throw new BusinessException("库存更新失败，请稍后重试");
		}
	}

	public boolean decrease(Connection con, int productId, int quantity) throws BusinessException {
		try {
			return inventoryDao.decrease(con, productId, quantity);
		} catch (SQLException e) {
			throw new BusinessException("库存更新失败，请稍后重试");
		}
	}

	public String exportTxt(User operator, String keyword) throws BusinessException {
		StringBuilder sb = new StringBuilder();
		sb.append('\uFEFF');
		for (Inventory i : listInventory(operator, null, null, null, null, null, null, null)) {
			sb.append(String.join("\t",
					i.getProductCode() == null ? "" : i.getProductCode(),
					i.getProductName() == null ? "" : i.getProductName(),
					i.getCategory() == null ? "" : i.getCategory(),
					i.getUnit() == null ? "" : i.getUnit(),
					String.valueOf(i.getQuantity()),
					i.getPurchasePrice() == null ? "0" : i.getPurchasePrice().toPlainString(),
					i.getInventoryValue() == null ? "0" : i.getInventoryValue().toPlainString()));
			sb.append('\n');
		}
		return sb.toString();
	}
}
