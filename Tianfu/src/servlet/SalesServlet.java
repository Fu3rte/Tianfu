package servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import bean.SalesOrder;
import bean.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.BusinessException;
import service.MasterService;
import service.SalesService;
import service.UserService;
import service.ServiceRegistry;
@WebServlet("/sales")
public class SalesServlet extends BaseServlet {

	private static final long serialVersionUID = 1L;
	private final SalesService salesService = ServiceRegistry.salesService();
	private final MasterService masterService = ServiceRegistry.masterService();
	private final UserService userService = ServiceRegistry.userService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		if (!user.canViewSales()) {
			deny(req, resp, "没有查看销售单的权限");
			return;
		}
		String action = param(req, "action");
		if ("add".equals(action)) {
			if (!user.canManageSales()) {
				deny(req, resp, "没有新增销售单的权限");
				return;
			}
			loadFormData(req, user);
			forward(req, resp, "salesForm.jsp");
			return;
		}
		if ("detail".equals(action)) {
			Integer id = intParam(req, "id");
			if (id == null) {
				deny(req, resp, "缺少销售单编号");
				return;
			}
			try {
				SalesOrder order = salesService.findOrder(user, id.intValue());
				markOrder(order, user);
				req.setAttribute("order", order);
				loadAssignees(req, user);
				forward(req, resp, "salesDetail.jsp");
			} catch (BusinessException e) {
				req.setAttribute("error", e.getMessage());
				loadList(req, user);
				forward(req, resp, "salesList.jsp");
			}
			return;
		}
		loadList(req, user);
		forward(req, resp, "salesList.jsp");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		if (!user.canViewSales()) {
			deny(req, resp, "没有操作销售单的权限");
			return;
		}
		String action = param(req, "action");
		try {
			if ("save".equals(action)) {
				if (!user.canManageSales()) {
					throw new BusinessException("没有新增销售单的权限");
				}
				Integer storeId = intParam(req, "storeId");
				Integer productId = intParam(req, "productId");
				Integer quantity = intParam(req, "quantity");
				Integer assigneeId = intParam(req, "assigneeId");
				String remark = param(req, "remark");
				String quantityText = param(req, "quantity");
				try {
					if (storeId == null) {
						throw new BusinessException("storeId", "请选择门店");
					}
					if (productId == null) {
						throw new BusinessException("productId", "请选择商品");
					}
					if (quantity == null) {
						throw new BusinessException("quantity", "要货数量必须是大于0的整数");
					}
					int id = salesService.addOrder(user, storeId.intValue(),
							productId.intValue(), quantity.intValue(),
							assigneeId, remark);
					redirect(req, resp, "/sales?action=detail&id=" + id + "&msg=added");
				} catch (BusinessException e) {
					req.setAttribute("error", e.getMessage());
					req.setAttribute("errorField", e.getField());
					req.setAttribute("formStoreId", storeId);
					req.setAttribute("formProductId", productId);
					req.setAttribute("formQuantity", quantity);
					req.setAttribute("formQuantityText", quantityText);
					req.setAttribute("formAssigneeId", assigneeId);
					req.setAttribute("formRemark", remark);
					loadFormData(req, user);
					forward(req, resp, "salesForm.jsp");
				}
			} else if ("delete".equals(action)) {
				Integer id = intParam(req, "id");
				if (id == null) {
					throw new BusinessException("缺少销售单编号");
				}
				salesService.deleteOrder(user, id.intValue());
				redirect(req, resp, "/sales?msg=deleted");
			} else if ("assign".equals(action)) {
				Integer id = intParam(req, "id");
				Integer employeeId = intParam(req, "employeeId");
				String employeeIdText = param(req, "employeeId");
				if (id == null) {
					throw new BusinessException("缺少销售单编号");
				}
				try {
					if (employeeId == null) {
						throw new BusinessException("employeeId", "请选择发货人");
					}
					salesService.assignShipper(user, id.intValue(), employeeId.intValue());
					redirect(req, resp, "/sales?action=detail&id=" + id + "&msg=assigned");
				} catch (BusinessException e) {
					req.setAttribute("error", e.getMessage());
					req.setAttribute("errorField", e.getField());
					req.setAttribute("formEmployeeId", employeeIdText);
					SalesOrder order = salesService.findOrder(user, id.intValue());
					markOrder(order, user);
					req.setAttribute("order", order);
					loadAssignees(req, user);
					forward(req, resp, "salesDetail.jsp");
				}
			} else if ("ship".equals(action)) {
				Integer id = intParam(req, "id");
				if (id == null) {
					throw new BusinessException("缺少销售单编号");
				}
				try {
					salesService.shipOrder(user, id.intValue());
					redirect(req, resp, "/sales?action=detail&id=" + id + "&msg=shipped");
				} catch (BusinessException e) {
					req.setAttribute("error", e.getMessage());
					try {
						SalesOrder order = salesService.findOrder(user, id.intValue());
						markOrder(order, user);
						req.setAttribute("order", order);
						loadAssignees(req, user);
						forward(req, resp, "salesDetail.jsp");
					} catch (BusinessException ex) {
						loadList(req, user);
						forward(req, resp, "salesList.jsp");
					}
				}
			} else {
				throw new BusinessException("不支持的操作");
			}
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			loadList(req, user);
			forward(req, resp, "salesList.jsp");
		}
	}

	private void loadList(HttpServletRequest req, User user) {
		String orderNo = param(req, "orderNo");
		String remark = param(req, "remark");
		String status = param(req, "status");
		Integer storeId = intParam(req, "storeId");
		Integer productId = intParam(req, "productId");
		Integer qty = intParam(req, "qty");
		Integer creatorId = intParam(req, "creatorId");
		Integer assigneeId = intParam(req, "assigneeId");
		Integer shipAssigneeId = intParam(req, "shipAssigneeId");
		String shippedDate = param(req, "shippedDate");
		req.setAttribute("orderNo", orderNo);
		req.setAttribute("remark", remark);
		req.setAttribute("status", status);
		req.setAttribute("storeId", storeId);
		req.setAttribute("productId", productId);
		req.setAttribute("qty", param(req, "qty"));
		req.setAttribute("amount", param(req, "amount"));
		req.setAttribute("creatorId", creatorId);
		req.setAttribute("assigneeId", assigneeId);
		req.setAttribute("shipAssigneeId", shipAssigneeId);
		req.setAttribute("shippedDate", shippedDate);
		req.setAttribute("canCreateSales", Boolean.valueOf(user.canManageSales()));
		try {
			List<SalesOrder> orders = salesService.listOrders(user, orderNo, remark, storeId, productId,
					qty, decimalParam(req, "amount"), status, creatorId, assigneeId, shipAssigneeId,
					shippedDate);
			for (SalesOrder order : orders) {
				order.setDeletable(order.canDeleteBy(user));
			}
			req.setAttribute("orders", orders);
			req.setAttribute("stores", masterService.listActiveStores());
			req.setAttribute("products", masterService.listActiveProducts());
			loadListOptions(req, user);
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			req.setAttribute("orders", new ArrayList<SalesOrder>());
		}
	}

	private void loadListOptions(HttpServletRequest req, User user) {
		req.setAttribute("creatorOptions", creatorOptionList(user, userService));
		req.setAttribute("assigneeOptions", deptStaffOptions(user, userService, "OPS"));
		req.setAttribute("shipperOptions", logStaffOptions(user, userService));
	}

	private void markOrder(SalesOrder order, User user) {
		order.setAssignable(order.canAssignShipperBy(user));
		order.setShippable(order.canShipBy(user));
		order.setDeletable(order.canDeleteBy(user));
	}

	private void loadFormData(HttpServletRequest req, User user) {
		req.setAttribute("managerForm", Boolean.valueOf(user.isManager()));
		try {
			req.setAttribute("stores", masterService.listActiveStores());
			req.setAttribute("products", masterService.listActiveProducts());
			req.setAttribute("assignees", userService.listActiveEmployeesByDepartment(user, user.getDepartmentId()));
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
		}
	}

	private void loadAssignees(HttpServletRequest req, User user) {
		if (user.isManager() && "LOG".equals(user.getDepartmentCode())) {
			try {
				req.setAttribute("shipAssignees",
						userService.listActiveEmployeesByDepartment(user, user.getDepartmentId()));
			} catch (BusinessException e) {
				req.setAttribute("error", e.getMessage());
			}
		}
	}
}
