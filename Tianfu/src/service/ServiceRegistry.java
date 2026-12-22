package service;

/**
 * 服务注册类：集中创建并对外提供各 Service 的单例，
 * 避免 Servlet/Filter 各自 new Service 造成生命周期分散和锁对象不共享。
 */
public final class ServiceRegistry {

	private static final UserService USER_SERVICE = new UserService();
	private static final MasterService MASTER_SERVICE = new MasterService();
	private static final PurchaseService PURCHASE_SERVICE = new PurchaseService();
	private static final SalesService SALES_SERVICE = new SalesService();
	private static final InventoryService INVENTORY_SERVICE = new InventoryService();
	private static final ProfitService PROFIT_SERVICE = new ProfitService();

	private ServiceRegistry() {
	}

	public static UserService userService() {
		return USER_SERVICE;
	}

	public static MasterService masterService() {
		return MASTER_SERVICE;
	}

	public static PurchaseService purchaseService() {
		return PURCHASE_SERVICE;
	}

	public static SalesService salesService() {
		return SALES_SERVICE;
	}

	public static InventoryService inventoryService() {
		return INVENTORY_SERVICE;
	}

	public static ProfitService profitService() {
		return PROFIT_SERVICE;
	}
}
