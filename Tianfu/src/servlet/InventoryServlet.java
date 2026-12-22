package servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import bean.Inventory;
import bean.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.BusinessException;
import service.InventoryService;
import service.ServiceRegistry;

@WebServlet("/inventory")
public class InventoryServlet extends BaseServlet {

	private static final long serialVersionUID = 1L;
	private final InventoryService inventoryService = ServiceRegistry.inventoryService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		if (!user.canViewInventory()) {
			deny(req, resp, "没有查看库存的权限");
			return;
		}
		String action = param(req, "action");
		if ("export".equals(action)) {
			if (!user.canExportInventory()) {
				deny(req, resp, "没有导出库存的权限");
				return;
			}
			exportTxt(req, resp, user);
			return;
		}
		loadList(req, user);
		forward(req, resp, "inventoryList.jsp");
	}

	private void loadList(HttpServletRequest req, User user) {
		req.setAttribute("code", param(req, "code"));
		req.setAttribute("name", param(req, "name"));
		req.setAttribute("category", param(req, "category"));
		req.setAttribute("unit", param(req, "unit"));
		req.setAttribute("qty", param(req, "qty"));
		req.setAttribute("purchasePrice", param(req, "purchasePrice"));
		req.setAttribute("amount", param(req, "amount"));
		req.setAttribute("canExportInventory", Boolean.valueOf(user.canExportInventory()));
		req.setAttribute("categories", bean.Product.CATEGORIES);
		try {
			req.setAttribute("inventoryList", inventoryService.listInventory(user, param(req, "code"),
					param(req, "name"), param(req, "category"), param(req, "unit"), intParam(req, "qty"),
					decimalParam(req, "purchasePrice"), decimalParam(req, "amount")));
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			req.setAttribute("inventoryList", new ArrayList<Inventory>());
		}
	}

	private void exportTxt(HttpServletRequest req, HttpServletResponse resp, User user) throws IOException {
		resp.setContentType("text/plain;charset=UTF-8");
		resp.setHeader("Content-Disposition", "attachment; filename=\"inventory.txt\"");
		PrintWriter writer = resp.getWriter();
		try {
			writer.write(inventoryService.exportTxt(user, param(req, "keyword")));
		} catch (BusinessException e) {
			writer.write("导出失败：" + e.getMessage());
		}
	}
}
