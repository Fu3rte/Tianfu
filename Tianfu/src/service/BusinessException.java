package service;

public class BusinessException extends Exception {

	private static final long serialVersionUID = 1L;

	private final String field;

	public BusinessException(String message) {
		this(null, message);
	}

	public BusinessException(String field, String message) {
		super(message);
		this.field = field;
	}

	public String getField() {
		return field;
	}
}
