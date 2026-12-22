package servlet;

import java.io.IOException;
import java.util.ArrayList;

import bean.Store;
import bean.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.BusinessException;
import service.MasterService;
import service.ServiceRegistry;
@WebServlet("/stores")
public class StoreServlet extends BaseServlet {

	private static final long serialVersionUID = 1L;
	private final MasterService masterService = ServiceRegistry.masterService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		if (!user.canViewStores()) {
			deny(req, resp, "没有查看门店的权限");
			return;
		}
		String action = param(req, "action");
		if ("add".equals(action) || "edit".equals(action)) {
			if (!user.canManageStores()) {
				deny(req, resp, "只有运营经理可以维护门店");
				return;
			}
			if ("edit".equals(action)) {
				Integer id = intParam(req, "id");
				try {
					if (id == null) {
						throw new BusinessException("缺少门店编号");
					}
					req.setAttribute("store", masterService.findStore(id.intValue()));
				} catch (BusinessException e) {
					req.setAttribute("error", e.getMessage());
				}
			}
			forward(req, resp, "storeForm.jsp");
			return;
		}
		loadList(req, user);
		forward(req, resp, "storeList.jsp");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		if (!user.canManageStores()) {
			deny(req, resp, "只有运营经理可以维护门店");
			return;
		}
		String action = param(req, "action");
		try {
			if ("save".equals(action)) {
				Store s = new Store();
				Integer id = intParam(req, "id");
				s.setId(id == null ? 0 : id.intValue());
				s.setName(param(req, "name"));
				s.setRegion(param(req, "region"));
				s.setAddress(param(req, "address"));
				s.setContact(param(req, "contact"));
				s.setPhone(param(req, "phone"));
				try {
					masterService.saveStore(user, s);
					redirect(req, resp, "/stores?msg=" + (s.getId() > 0 ? "updated" : "added"));
				} catch (BusinessException e) {
					req.setAttribute("error", e.getMessage());
					req.setAttribute("errorField", e.getField());
					if (s.getId() > 0) {
						try {
							Store old = masterService.findStore(s.getId());
							if (old != null) {
								s.setCode(old.getCode());
							}
						} catch (BusinessException ignore) {
						}
					}
					req.setAttribute("store", s);
					forward(req, resp, "storeForm.jsp");
				}
			} else if ("disable".equals(action)) {
				Integer id = intParam(req, "id");
				if (id == null) {
					throw new BusinessException("缺少门店编号");
				}
				masterService.disableStore(user, id.intValue());
				redirect(req, resp, "/stores?msg=disabled");
			} else {
				throw new BusinessException("不支持的操作");
			}
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			loadList(req, user);
			forward(req, resp, "storeList.jsp");
		}
	}

	private void loadList(HttpServletRequest req, User user) {
		req.setAttribute("canManageStores", Boolean.valueOf(user.canManageStores()));
		req.setAttribute("code", param(req, "code"));
		req.setAttribute("name", param(req, "name"));
		req.setAttribute("region", param(req, "region"));
		req.setAttribute("address", param(req, "address"));
		req.setAttribute("contact", param(req, "contact"));
		req.setAttribute("phone", param(req, "phone"));
		req.setAttribute("status", param(req, "status"));
		try {
			req.setAttribute("stores", masterService.listStores(param(req, "code"), param(req, "name"),
					param(req, "region"), param(req, "address"), param(req, "contact"),
					param(req, "phone"), param(req, "status")));
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			req.setAttribute("stores", new ArrayList<Store>());
		}
	}
}
