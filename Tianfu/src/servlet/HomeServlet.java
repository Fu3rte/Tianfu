package servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import bean.HomeMenu;
import bean.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.BusinessException;
import service.ProfitService;
import service.ServiceRegistry;

@WebServlet("/home")
public class HomeServlet extends BaseServlet {

	private static final long serialVersionUID = 1L;
	private final ProfitService profitService = ServiceRegistry.profitService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User me = currentUser(req);
		String ctx = req.getContextPath();
		List<HomeMenu> menus = new ArrayList<HomeMenu>();
		if (me.isBoss()) {
			menus.add(new HomeMenu("HR管理", "创建、修改、禁用、复职HR。", ctx + "/hrManagers"));
		}
		if (me.canViewEmployeesPage()) {
			if (me.isBusinessManager()) {
				menus.add(new HomeMenu("本部门人员", "查看本部门人员档案。", ctx + "/employees"));
			} else {
				menus.add(new HomeMenu("员工管理", "查看员工档案和入职、离职、复职记录。", ctx + "/employees"));
			}
		}
		if (me.canViewSuppliers()) {
			menus.add(new HomeMenu("供应商管理", "维护供应商。", ctx + "/suppliers"));
		}
		if (me.canViewProducts()) {
			menus.add(new HomeMenu("商品资料", "查看商品名称、分类、单位和价格。", ctx + "/products"));
		}
		if (me.canViewStores()) {
			menus.add(new HomeMenu("门店管理", "维护门店资料，门店编号自动生成。", ctx + "/stores"));
		}
		if (me.canViewPurchases()) {
			if ("LOG".equals(me.getDepartmentCode())) {
				menus.add(new HomeMenu("采购入库任务", "查看待收货任务并按单入库。", ctx + "/purchase"));
			} else {
				menus.add(new HomeMenu("采购单", "采购下单、查询和验收入库。", ctx + "/purchase"));
			}
		}
		if (me.canViewSales()) {
			if ("LOG".equals(me.getDepartmentCode())) {
				menus.add(new HomeMenu("门店配送任务", "查看待配送任务并按单出库。", ctx + "/sales"));
			} else {
				menus.add(new HomeMenu("门店要货单", "门店要货、查询和配送出库。", ctx + "/sales"));
			}
		}
		if (me.canViewInventory()) {
			menus.add(new HomeMenu("库存查询", "查看商品库存数量和库存金额。", ctx + "/inventory"));
		}
		req.setAttribute("menus", menus);
		if (me.isBoss()) {
			try {
				req.setAttribute("profit", profitService.getSummary());
			} catch (BusinessException e) {
				req.setAttribute("profitError", e.getMessage());
			}
		}
		forward(req, resp, "home.jsp");
	}
}
