package servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import bean.PurchaseOrder;
import bean.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.BusinessException;
import service.MasterService;
import service.PurchaseService;
import service.UserService;
import service.ServiceRegistry;

@WebServlet("/purchase")
public class PurchaseServlet extends BaseServlet {

	private static final long serialVersionUID = 1L;
	private final PurchaseService purchaseService = ServiceRegistry.purchaseService();
	private final MasterService masterService = ServiceRegistry.masterService();
	private final UserService userService = ServiceRegistry.userService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		if (!user.canViewPurchases()) {
			deny(req, resp, "没有查看采购单的权限");
			return;
		}
		String action = param(req, "action");
		if ("add".equals(action)) {
			if (!user.canManagePurchase()) {
				deny(req, resp, "没有新增采购单的权限");
				return;
			}
			loadFormData(req, user);
			forward(req, resp, "purchaseForm.jsp");
			return;
		}
		if ("detail".equals(action)) {
			Integer id = intParam(req, "id");
			if (id == null) {
				deny(req, resp, "缺少采购单编号");
				return;
			}
			try {
				PurchaseOrder order = purchaseService.findOrder(user, id.intValue());
				markOrder(order, user);
				req.setAttribute("order", order);
				loadAssignees(req, user);
				forward(req, resp, "purchaseDetail.jsp");
			} catch (BusinessException e) {
				req.setAttribute("error", e.getMessage());
				loadList(req, user);
				forward(req, resp, "purchaseList.jsp");
			}
			return;
		}
		if ("export".equals(action)) {
			if (!user.canExportPurchase()) {
				deny(req, resp, "没有导出采购单的权限");
				return;
			}
			exportTxt(req, resp, user);
			return;
		}
		loadList(req, user);
		forward(req, resp, "purchaseList.jsp");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		if (!user.canViewPurchases()) {
			deny(req, resp, "没有操作采购单的权限");
			return;
		}
		String action = param(req, "action");
		try {
			if ("save".equals(action)) {
				if (!user.canManagePurchase()) {
					throw new BusinessException("没有新增采购单的权限");
				}
				Integer supplierId = intParam(req, "supplierId");
				Integer productId = intParam(req, "productId");
				Integer quantity = intParam(req, "quantity");
				Integer assigneeId = intParam(req, "assigneeId");
				String remark = param(req, "remark");
				String quantityText = param(req, "quantity");
				try {
					if (supplierId == null) {
						throw new BusinessException("supplierId", "请选择供应商");
					}
					if (productId == null) {
						throw new BusinessException("productId", "请选择商品");
					}
					if (quantity == null) {
						throw new BusinessException("quantity", "采购数量必须是大于0的整数");
					}
					int id = purchaseService.addOrder(user, supplierId.intValue(),
							productId.intValue(), quantity.intValue(),
							assigneeId, remark);
					redirect(req, resp, "/purchase?action=detail&id=" + id + "&msg=added");
				} catch (BusinessException e) {
					req.setAttribute("error", e.getMessage());
					req.setAttribute("errorField", e.getField());
					req.setAttribute("formSupplierId", supplierId);
					req.setAttribute("formProductId", productId);
					req.setAttribute("formQuantity", quantity);
					req.setAttribute("formQuantityText", quantityText);
					req.setAttribute("formAssigneeId", assigneeId);
					req.setAttribute("formRemark", remark);
					loadFormData(req, user);
					forward(req, resp, "purchaseForm.jsp");
				}
			} else if ("delete".equals(action)) {
				Integer id = intParam(req, "id");
				if (id == null) {
					throw new BusinessException("缺少采购单编号");
				}
				purchaseService.deleteOrder(user, id.intValue());
				redirect(req, resp, "/purchase?msg=deleted");
			} else if ("assign".equals(action)) {
				Integer id = intParam(req, "id");
				Integer employeeId = intParam(req, "employeeId");
				String employeeIdText = param(req, "employeeId");
				if (id == null) {
					throw new BusinessException("缺少采购单编号");
				}
				try {
					if (employeeId == null) {
						throw new BusinessException("employeeId", "请选择收货人");
					}
					purchaseService.assignReceiver(user, id.intValue(), employeeId.intValue());
					redirect(req, resp, "/purchase?action=detail&id=" + id + "&msg=assigned");
				} catch (BusinessException e) {
					req.setAttribute("error", e.getMessage());
					req.setAttribute("errorField", e.getField());
					req.setAttribute("formEmployeeId", employeeIdText);
					PurchaseOrder order = purchaseService.findOrder(user, id.intValue());
					markOrder(order, user);
					req.setAttribute("order", order);
					loadAssignees(req, user);
					forward(req, resp, "purchaseDetail.jsp");
				}
			} else if ("receive".equals(action)) {
				Integer id = intParam(req, "id");
				if (id == null) {
					throw new BusinessException("缺少采购单编号");
				}
				try {
					purchaseService.receiveOrder(user, id.intValue());
					redirect(req, resp, "/purchase?action=detail&id=" + id + "&msg=received");
				} catch (BusinessException e) {
					req.setAttribute("error", e.getMessage());
					try {
						PurchaseOrder order = purchaseService.findOrder(user, id.intValue());
						markOrder(order, user);
						req.setAttribute("order", order);
						loadAssignees(req, user);
						forward(req, resp, "purchaseDetail.jsp");
					} catch (BusinessException ex) {
						loadList(req, user);
						forward(req, resp, "purchaseList.jsp");
					}
				}
			} else {
				throw new BusinessException("不支持的操作");
			}
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			loadList(req, user);
			forward(req, resp, "purchaseList.jsp");
		}
	}

	private void loadList(HttpServletRequest req, User user) {
		String orderNo = param(req, "orderNo");
		String remark = param(req, "remark");
		String status = param(req, "status");
		Integer supplierId = intParam(req, "supplierId");
		Integer productId = intParam(req, "productId");
		Integer qty = intParam(req, "qty");
		Integer creatorId = intParam(req, "creatorId");
		Integer assigneeId = intParam(req, "assigneeId");
		Integer receiveAssigneeId = intParam(req, "receiveAssigneeId");
		String receivedDate = param(req, "receivedDate");
		req.setAttribute("orderNo", orderNo);
		req.setAttribute("remark", remark);
		req.setAttribute("status", status);
		req.setAttribute("supplierId", supplierId);
		req.setAttribute("productId", productId);
		req.setAttribute("qty", param(req, "qty"));
		req.setAttribute("amount", param(req, "amount"));
		req.setAttribute("creatorId", creatorId);
		req.setAttribute("assigneeId", assigneeId);
		req.setAttribute("receiveAssigneeId", receiveAssigneeId);
		req.setAttribute("receivedDate", receivedDate);
		req.setAttribute("canCreatePurchase", Boolean.valueOf(user.canManagePurchase()));
		req.setAttribute("canExportPurchase", Boolean.valueOf(user.canExportPurchase()));
		try {
			List<PurchaseOrder> orders = purchaseService.listOrders(user, orderNo, remark, supplierId,
					productId, qty, decimalParam(req, "amount"), status, creatorId, assigneeId,
					receiveAssigneeId, receivedDate);
			for (PurchaseOrder order : orders) {
				order.setDeletable(order.canDeleteBy(user));
			}
			req.setAttribute("orders", orders);
			req.setAttribute("suppliers", masterService.listActiveSuppliers());
			req.setAttribute("products", masterService.listActiveProducts());
			loadListOptions(req, user);
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			req.setAttribute("orders", new ArrayList<PurchaseOrder>());
		}
	}

	private void loadListOptions(HttpServletRequest req, User user) {
		req.setAttribute("creatorOptions", creatorOptionList(user, userService));
		req.setAttribute("assigneeOptions", deptStaffOptions(user, userService, "PUR"));
		req.setAttribute("receiverOptions", logStaffOptions(user, userService));
	}

	private void markOrder(PurchaseOrder order, User user) {
		order.setAssignable(order.canAssignReceiverBy(user));
		order.setReceivable(order.canReceiveBy(user));
		order.setDeletable(order.canDeleteBy(user));
	}

	private void loadFormData(HttpServletRequest req, User user) {
		req.setAttribute("managerForm", Boolean.valueOf(user.isManager()));
		try {
			req.setAttribute("suppliers", masterService.listActiveSuppliers());
			req.setAttribute("products", masterService.listActiveProducts());
			req.setAttribute("assignees", userService.listActiveEmployeesByDepartment(user, user.getDepartmentId()));
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
		}
	}

	private void loadAssignees(HttpServletRequest req, User user) {
		if (user.isManager() && "LOG".equals(user.getDepartmentCode())) {
			try {
				req.setAttribute("receiveAssignees",
						userService.listActiveEmployeesByDepartment(user, user.getDepartmentId()));
			} catch (BusinessException e) {
				req.setAttribute("error", e.getMessage());
			}
		}
	}

	private void exportTxt(HttpServletRequest req, HttpServletResponse resp, User user) throws IOException {
		resp.setContentType("text/plain;charset=UTF-8");
		resp.setHeader("Content-Disposition", "attachment; filename=\"purchase_orders.txt\"");
		PrintWriter writer = resp.getWriter();
		try {
			writer.write(purchaseService.exportTxt(user, param(req, "orderNo"), param(req, "remark"),
					intParam(req, "supplierId"), param(req, "status")));
		} catch (BusinessException e) {
			writer.write("导出失败：" + e.getMessage());
		}
	}
}
