package bean;

public class HomeMenu {

	private String title;
	private String description;
	private String href;

	public HomeMenu() {
	}

	public HomeMenu(String title, String description, String href) {
		this.title = title;
		this.description = description;
		this.href = href;
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public String getHref() {
		return href;
	}
}
