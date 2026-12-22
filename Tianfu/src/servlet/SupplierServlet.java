package servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import bean.Supplier;
import bean.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import service.BusinessException;
import service.MasterService;
import service.ServiceRegistry;

@WebServlet("/suppliers")
@MultipartConfig
public class SupplierServlet extends BaseServlet {

	private static final long serialVersionUID = 1L;
	private final MasterService masterService = ServiceRegistry.masterService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		if (!user.canViewSuppliers()) {
			deny(req, resp, "没有查看供应商的权限");
			return;
		}
		String action = param(req, "action");
		if ("add".equals(action) || "edit".equals(action)) {
			if (!user.canManageSuppliers()) {
				deny(req, resp, "只有采购经理可以维护供应商");
				return;
			}
			if ("edit".equals(action)) {
				Integer id = intParam(req, "id");
				try {
					if (id == null) {
						throw new BusinessException("缺少供应商编号");
					}
					req.setAttribute("supplier", masterService.findSupplier(id.intValue()));
				} catch (BusinessException e) {
					req.setAttribute("error", e.getMessage());
				}
			}
			forward(req, resp, "supplierForm.jsp");
			return;
		}
		loadList(req, user);
		forward(req, resp, "supplierList.jsp");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		if (!user.canManageSuppliers()) {
			deny(req, resp, "只有采购经理可以维护供应商");
			return;
		}
		String action = param(req, "action");
		try {
			if ("save".equals(action)) {
				Supplier s = new Supplier();
				Integer id = intParam(req, "id");
				s.setId(id == null ? 0 : id.intValue());
				s.setName(param(req, "name"));
				s.setContact(param(req, "contact"));
				s.setPhone(param(req, "phone"));
				s.setAddress(param(req, "address"));
				try {
					masterService.saveSupplier(user, s);
					redirect(req, resp, "/suppliers?msg=" + (s.getId() > 0 ? "updated" : "added"));
				} catch (BusinessException e) {
					req.setAttribute("error", e.getMessage());
					req.setAttribute("errorField", e.getField());
					req.setAttribute("supplier", s);
					forward(req, resp, "supplierForm.jsp");
				}
			} else if ("disable".equals(action)) {
				Integer id = intParam(req, "id");
				if (id == null) {
					throw new BusinessException("缺少供应商编号");
				}
				masterService.disableSupplier(user, id.intValue());
				redirect(req, resp, "/suppliers?msg=disabled");
			} else if ("import".equals(action)) {
				Part part = req.getPart("file");
				if (part == null || part.getSize() == 0) {
					throw new BusinessException("请选择要导入的TXT文件");
				}
				int count = masterService.importSuppliersTxt(user, part.getInputStream());
				redirect(req, resp, "/suppliers?msg=imported&count=" + count);
			} else {
				throw new BusinessException("不支持的操作");
			}
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			loadList(req, user);
			forward(req, resp, "supplierList.jsp");
		}
	}

	private void loadList(HttpServletRequest req, User user) {
		req.setAttribute("canManageSuppliers", Boolean.valueOf(user.canManageSuppliers()));
		req.setAttribute("canImportMasterData", Boolean.valueOf(user.canImportMasterData()));
		req.setAttribute("name", param(req, "name"));
		req.setAttribute("contact", param(req, "contact"));
		req.setAttribute("phone", param(req, "phone"));
		req.setAttribute("address", param(req, "address"));
		req.setAttribute("status", param(req, "status"));
		try {
			req.setAttribute("suppliers", masterService.listSuppliers(param(req, "name"),
					param(req, "contact"), param(req, "phone"), param(req, "address"),
					param(req, "status")));
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			req.setAttribute("suppliers", new ArrayList<Supplier>());
		}
	}
}
