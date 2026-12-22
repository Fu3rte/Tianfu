package service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;

import bean.ProfitSummary;
import dao.ProfitDao;

public class ProfitService {

	private final ProfitDao profitDao = new ProfitDao();

	ProfitService() {
	}

	public ProfitSummary getSummary() throws BusinessException {
		try {
			ProfitSummary summary = profitDao.findSummary();
			if (summary == null) {
				summary = new ProfitSummary();
			}
			BigDecimal sales = summary.getSalesAmount() == null ? BigDecimal.ZERO : summary.getSalesAmount();
			BigDecimal cost = summary.getSalesCost() == null ? BigDecimal.ZERO : summary.getSalesCost();
			BigDecimal inventory = summary.getInventoryAmount() == null ? BigDecimal.ZERO : summary.getInventoryAmount();
			summary.setSalesAmount(sales.setScale(2, RoundingMode.HALF_UP));
			summary.setSalesCost(cost.setScale(2, RoundingMode.HALF_UP));
			summary.setGrossProfit(sales.subtract(cost).setScale(2, RoundingMode.HALF_UP));
			summary.setInventoryAmount(inventory.setScale(2, RoundingMode.HALF_UP));
			return summary;
		} catch (SQLException e) {
			throw new BusinessException("盈利情况查询失败，请稍后重试");
		}
	}
}
