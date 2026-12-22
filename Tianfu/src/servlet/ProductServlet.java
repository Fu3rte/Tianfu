package servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import bean.Product;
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

@WebServlet("/products")
@MultipartConfig
public class ProductServlet extends BaseServlet {

	private static final long serialVersionUID = 1L;
	private final MasterService masterService = ServiceRegistry.masterService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		if (!user.canViewProducts()) {
			deny(req, resp, "没有查看商品的权限");
			return;
		}
		String action = param(req, "action");
		if ("add".equals(action) || "edit".equals(action)) {
			if (!user.canManageProducts()) {
				deny(req, resp, "只有采购经理可以维护商品");
				return;
			}
			if ("edit".equals(action)) {
				Integer id = intParam(req, "id");
				try {
					if (id == null) {
						throw new BusinessException("缺少商品编号");
					}
					req.setAttribute("product", masterService.findProduct(id.intValue()));
				} catch (BusinessException e) {
					req.setAttribute("error", e.getMessage());
				}
			}
			req.setAttribute("categories", Product.CATEGORIES);
			forward(req, resp, "productForm.jsp");
			return;
		}
		loadList(req, user);
		forward(req, resp, "productList.jsp");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {
		User user = currentUser(req);
		if (!user.canManageProducts()) {
			deny(req, resp, "只有采购经理可以维护商品");
			return;
		}
		String action = param(req, "action");
		try {
			if ("save".equals(action)) {
				Product p = new Product();
				Integer id = intParam(req, "id");
				p.setId(id == null ? 0 : id.intValue());
				p.setName(param(req, "name"));
				p.setCategory(param(req, "category"));
				p.setUnit(param(req, "unit"));
				p.setStatus(param(req, "status").isEmpty() ? "ACTIVE" : param(req, "status"));
				String purchasePriceText = param(req, "purchasePrice");
				String salePriceText = param(req, "salePrice");
				try {
					try {
						p.setPurchasePrice(parsePrice(purchasePriceText, "采购价"));
					} catch (BusinessException e) {
						throw new BusinessException("purchasePrice", e.getMessage());
					}
					try {
						p.setSalePrice(parsePrice(salePriceText, "零售价"));
					} catch (BusinessException e) {
						throw new BusinessException("salePrice", e.getMessage());
					}
					masterService.saveProduct(user, p);
					redirect(req, resp, "/products?msg=" + (p.getId() > 0 ? "updated" : "added"));
				} catch (BusinessException e) {
					req.setAttribute("error", e.getMessage());
					req.setAttribute("errorField", e.getField());
					req.setAttribute("formPurchasePrice", purchasePriceText);
					req.setAttribute("formSalePrice", salePriceText);
					if (p.getId() > 0) {
						try {
							Product old = masterService.findProduct(p.getId());
							if (old != null) {
								p.setCode(old.getCode());
							}
						} catch (BusinessException ignore) {
						}
					}
					req.setAttribute("product", p);
					req.setAttribute("categories", Product.CATEGORIES);
					forward(req, resp, "productForm.jsp");
				}
			} else if ("disable".equals(action)) {
				Integer id = intParam(req, "id");
				if (id == null) {
					throw new BusinessException("缺少商品编号");
				}
				masterService.disableProduct(user, id.intValue());
				redirect(req, resp, "/products?msg=disabled");
			} else if ("import".equals(action)) {
				Part part = req.getPart("file");
				if (part == null || part.getSize() == 0) {
					throw new BusinessException("请选择要导入的TXT文件");
				}
				int count = masterService.importProductsTxt(user, part.getInputStream());
				redirect(req, resp, "/products?msg=imported&count=" + count);
			} else {
				throw new BusinessException("不支持的操作");
			}
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			loadList(req, user);
			forward(req, resp, "productList.jsp");
		}
	}

	private BigDecimal parsePrice(String value, String label) throws BusinessException {
		return masterService.parsePrice(value, label);
	}

	private void loadList(HttpServletRequest req, User user) {
		req.setAttribute("canManageProducts", Boolean.valueOf(user.canManageProducts()));
		req.setAttribute("canImportMasterData", Boolean.valueOf(user.canImportMasterData()));
		req.setAttribute("code", param(req, "code"));
		req.setAttribute("name", param(req, "name"));
		req.setAttribute("category", param(req, "category"));
		req.setAttribute("unit", param(req, "unit"));
		req.setAttribute("purchasePrice", param(req, "purchasePrice"));
		req.setAttribute("salePrice", param(req, "salePrice"));
		req.setAttribute("status", param(req, "status"));
		try {
			req.setAttribute("products", masterService.listProducts(param(req, "code"),
					param(req, "name"), param(req, "category"), param(req, "unit"),
					decimalParam(req, "purchasePrice"), decimalParam(req, "salePrice"),
					param(req, "status")));
			req.setAttribute("categories", Product.CATEGORIES);
		} catch (BusinessException e) {
			req.setAttribute("error", e.getMessage());
			req.setAttribute("products", new ArrayList<Product>());
			req.setAttribute("categories", Product.CATEGORIES);
		}
	}
}
