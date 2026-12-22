package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import bean.ProfitSummary;
import util.DBUtility;

public class ProfitDao {

	public ProfitSummary findSummary() throws SQLException {
		String sql = "SELECT "
				+ "COALESCE((SELECT SUM(total_amount) FROM sales_order WHERE status = 'SHIPPED'), 0) AS sales_amount, "
				+ "COALESCE((SELECT SUM(total_cost) FROM sales_order WHERE status = 'SHIPPED'), 0) AS sales_cost, "
				+ "COALESCE((SELECT SUM(i.qty * p.purchase_price) FROM inventory i "
				+ "JOIN product p ON p.id = i.product_id), 0) AS inventory_amount";
		try (Connection con = DBUtility.getConnection();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			ProfitSummary summary = new ProfitSummary();
			if (rs.next()) {
				summary.setSalesAmount(rs.getBigDecimal("sales_amount"));
				summary.setSalesCost(rs.getBigDecimal("sales_cost"));
				summary.setInventoryAmount(rs.getBigDecimal("inventory_amount"));
			}
			return summary;
		}
	}
}
