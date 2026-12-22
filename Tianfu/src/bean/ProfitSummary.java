package bean;

import java.math.BigDecimal;

public class ProfitSummary {

	private BigDecimal salesAmount;
	private BigDecimal salesCost;
	private BigDecimal grossProfit;
	private BigDecimal inventoryAmount;

	public BigDecimal getSalesAmount() {
		return salesAmount;
	}

	public void setSalesAmount(BigDecimal salesAmount) {
		this.salesAmount = salesAmount;
	}

	public BigDecimal getSalesCost() {
		return salesCost;
	}

	public void setSalesCost(BigDecimal salesCost) {
		this.salesCost = salesCost;
	}

	public BigDecimal getGrossProfit() {
		return grossProfit;
	}

	public void setGrossProfit(BigDecimal grossProfit) {
		this.grossProfit = grossProfit;
	}

	public BigDecimal getInventoryAmount() {
		return inventoryAmount;
	}

	public void setInventoryAmount(BigDecimal inventoryAmount) {
		this.inventoryAmount = inventoryAmount;
	}
}
