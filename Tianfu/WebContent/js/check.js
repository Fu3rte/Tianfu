
function showTip(id, msg, ok) {
	var tip = document.getElementById(id);
	if (tip == null) {
		return;
	}
	tip.innerHTML = msg;
	tip.className = ok ? "tip ok" : "tip";
}

function trim(text) {
	return text.replace(/^\s+|\s+$/g, "");
}

function checkUsernameFormat(username) {
	username = trim(username || "");
	if (username == "") {
		return "用户名不能为空";
	}
	var error = "用户名必须至少8位，含2字母2数字及大小写";
	if (username.length < 8 || username.length > 30 || !/^[A-Za-z0-9]+$/.test(username)) {
		return error;
	}
	var letters = username.match(/[A-Za-z]/g);
	var digits = username.match(/[0-9]/g);
	if (letters == null || letters.length < 2 || digits == null || digits.length < 2
			|| !/[A-Z]/.test(username) || !/[a-z]/.test(username)) {
		return error;
	}
	return "";
}

function checkPasswordFormat(password) {
	if (!password) {
		return "密码不能为空";
	}
	var error = "密码必须至少8位，含2字母2数字及大小写";
	if (/\s/.test(password) || password.length < 8 || password.length > 50) {
		return error;
	}
	var letters = password.match(/[A-Za-z]/g);
	var digits = password.match(/[0-9]/g);
	if (letters == null || letters.length < 2 || digits == null || digits.length < 2
			|| !/[A-Z]/.test(password) || !/[a-z]/.test(password)) {
		return error;
	}
	return "";
}

function checkNameFormat(name) {
	name = trim(name);
	if (name == "") {
		return "姓名不能为空";
	}
	if (!/^[\u4e00-\u9fa5A-Za-z]+$/.test(name)) {
		return "姓名只能是汉字或者字母";
	}
	return "";
}

function checkPhoneFormat(phone) {
	phone = trim(phone);
	if (phone == "") {
		return "电话号码不能为空";
	}
	if (!/^[0-9]{11}$/.test(phone)) {
		return "电话号码必须是11位数字";
	}
	return "";
}

function checkEmailFormat(email) {
	email = trim(email);
	if (email == "") {
		return "邮箱不能为空";
	}
	if (!/^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(email)) {
		return "邮箱格式不正确";
	}
	return "";
}



function checkLogin() {
	var ok = true;
	var username = document.getElementById("username").value;
	var password = document.getElementById("password").value;
	var msg = checkUsernameFormat(username);
	showTip("tipUsername", msg, msg == "");
	if (msg != "") {
		ok = false;
	}
	msg = checkPasswordFormat(password);
	showTip("tipPassword", msg, msg == "");
	if (msg != "") {
		ok = false;
	}
	return ok;
}



function focusFirstError() {
	var ids = ["username", "password", "name", "region", "address", "contact", "phone", "email"];
	for (var i = 0; i < ids.length; i++) {
		var tipId = "tip" + ids[i].charAt(0).toUpperCase() + ids[i].substring(1);
		var tip = document.getElementById(tipId);
		if (tip != null && tip.innerHTML != "" && tip.className == "tip") {
			var input = document.getElementById(ids[i]);
			if (input != null) {
				input.focus();
			}
			return;
		}
	}
}



function checkUsernameExists() {
	var input = document.getElementById("username");
	if (input == null) {
		return;
	}
	var username = input.value;
	var msg = checkUsernameFormat(username);
	if (msg != "") {
		showTip("tipUsername", msg, false);
		return;
	}
	var current = document.getElementById("currentUsername");
	if (current != null && username == current.value) {
		showTip("tipUsername", "新用户名和原用户名相同", false);
		return;
	}

	showTip("tipUsername", "正在检查...", true);
	var exclude = document.getElementById("usernameExclude");
	var url = "checkUser?username=" + encodeURIComponent(username);
	if (exclude != null && exclude.value != "") {
		url += "&exclude=" + encodeURIComponent(exclude.value);
	}
	var xhr = new XMLHttpRequest();
	xhr.open("GET", url, true);
	xhr.onreadystatechange = function() {
		if (xhr.readyState == 4) {
			if (xhr.status == 200) {
				if (xhr.responseText == "1") {
					showTip("tipUsername", "用户名重复", false);
				} else {
					showTip("tipUsername", "可以使用", true);
				}
			} else {
				showTip("tipUsername", "检查失败，请稍后重试", false);
			}
		}
	};
	xhr.send(null);
}



function checkUpdateUsername() {
	var msg = checkUsernameFormat(document.getElementById("username").value);
	if (msg == "") {
		showTip("tipUsername", "", true);
		return true;
	}
	showTip("tipUsername", msg, false);
	return false;
}



function checkUpdatePassword() {
	var ok = true;
	var oldPassword = document.getElementById("oldPassword").value;
	var newPassword = document.getElementById("newPassword").value;
	var confirmPassword = document.getElementById("confirmPassword").value;
	var msg = "";

	if (oldPassword == "") {
		showTip("tipOld", "请输入原密码", false);
		ok = false;
	} else {
		showTip("tipOld", "", true);
	}

	msg = checkPasswordFormat(newPassword);
	if (msg != "") {
		showTip("tipNew", msg, false);
		ok = false;
	} else if (newPassword == oldPassword) {
		showTip("tipNew", "新密码不能和原密码相同", false);
		ok = false;
	} else {
		showTip("tipNew", "", true);
	}

	if (confirmPassword == "") {
		showTip("tipConfirm", "请再输入一次新密码", false);
		ok = false;
	} else if (confirmPassword != newPassword) {
		showTip("tipConfirm", "两次输入的新密码不一样", false);
		ok = false;
	} else {
		showTip("tipConfirm", "", true);
	}
	return ok;
}





function checkLoginField(field) {
	var el = document.getElementById(field);
	if (el == null) {
		return;
	}
	if (field == "username") {
		var msg = checkUsernameFormat(el.value);
		showTip("tipUsername", msg, msg == "");
	} else if (field == "password") {
		var msg2 = checkPasswordFormat(el.value);
		showTip("tipPassword", msg2, msg2 == "");
	}
}

function checkUpdatePasswordField(field) {
	var el = document.getElementById(field);
	if (el == null) {
		return;
	}
	var value = el.value;
	var msg = "";
	var tipId = "";
	if (field == "oldPassword") {
		msg = value == "" ? "请输入原密码" : "";
		tipId = "tipOld";
	} else if (field == "newPassword") {
		msg = checkPasswordFormat(value);
		if (msg == "" && value == document.getElementById("oldPassword").value) {
			msg = "新密码不能和原密码相同";
		}
		tipId = "tipNew";
	} else if (field == "confirmPassword") {
		var newValue = document.getElementById("newPassword").value;
		if (value == "") {
			msg = "请再输入一次新密码";
		} else if (value != newValue) {
			msg = "两次输入的新密码不一样";
		}
		tipId = "tipConfirm";
	}
	if (tipId != "") {
		showTip(tipId, msg, msg == "");
	}

	
	if (field == "newPassword") {
		var confirm = document.getElementById("confirmPassword");
		if (confirm != null && confirm.value != "") {
			var msg2 = confirm.value == value ? "" : "两次输入的新密码不一样";
			showTip("tipConfirm", msg2, msg2 == "");
		}
	}
}

function checkPasswordField(inputId, tipId) {
	var el = document.getElementById(inputId);
	if (el == null) {
		return;
	}
	var msg = checkPasswordFormat(el.value);
	showTip(tipId, msg, msg == "");
}

function checkOptionalPasswordField(inputId, tipId) {
	var el = document.getElementById(inputId);
	if (el == null) {
		return;
	}
	if (trim(el.value) == "") {
		showTip(tipId, "留空表示不修改", false);
		return;
	}
	var msg = checkPasswordFormat(el.value);
	showTip(tipId, msg, msg == "");
}

function checkRequiredField(inputId, tipId, label) {
	var el = document.getElementById(inputId);
	if (el == null) {
		return true;
	}
	var msg = trim(el.value) == "" ? label + "不能为空" : "";
	showTip(tipId, msg, msg == "");
	return msg == "";
}

function checkNameField(inputId, tipId) {
	var el = document.getElementById(inputId);
	if (el == null) {
		return;
	}
	var msg = checkNameFormat(el.value);
	showTip(tipId, msg, msg == "");
}

function checkPhoneField(inputId, tipId) {
	var el = document.getElementById(inputId);
	if (el == null) {
		return;
	}
	var msg = checkPhoneFormat(el.value);
	showTip(tipId, msg, msg == "");
}

function checkEmailField(inputId, tipId) {
	var el = document.getElementById(inputId);
	if (el == null) {
		return;
	}
	var msg = checkEmailFormat(el.value);
	showTip(tipId, msg, msg == "");
}

function checkPriceField(inputId, tipId) {
	var el = document.getElementById(inputId);
	if (el == null) {
		return;
	}
	var value = trim(el.value);
	var msg = "";
	if (value == "") {
		msg = "价格不能为空";
	} else if (!/^\d+(\.\d{1,2})?$/.test(value)) {
		msg = "价格格式不正确，最多两位小数";
	}
	showTip(tipId, msg, msg == "");
}

function checkEmployeeForm() {
	var ok = true;
	var username = document.getElementById("username");
	if (username != null) {
		var msg0 = checkUsernameFormat(username.value);
		showTip("tipUsername", msg0, msg0 == "");
		if (msg0 != "") {
			ok = false;
		}
	}
	var name = document.getElementById("name");
	if (name != null) {
		var msg = checkNameFormat(name.value);
		showTip("tipName", msg, msg == "");
		if (msg != "") {
			ok = false;
		}
	}
	var phone = document.getElementById("phone");
	if (phone != null) {
		var msg2 = checkPhoneFormat(phone.value);
		showTip("tipPhone", msg2, msg2 == "");
		if (msg2 != "") {
			ok = false;
		}
	}
	var email = document.getElementById("email");
	if (email != null) {
		var msg3 = checkEmailFormat(email.value);
		showTip("tipEmail", msg3, msg3 == "");
		if (msg3 != "") {
			ok = false;
		}
	}
	var initialPassword = document.getElementById("initialPassword");
	if (initialPassword != null) {
		var msg4 = checkPasswordFormat(initialPassword.value);
		showTip("tipInitialPassword", msg4, msg4 == "");
		if (msg4 != "") {
			ok = false;
		}
	}
	var newPassword = document.getElementById("newPassword");
	if (newPassword != null && trim(newPassword.value) != "") {
		var msg5 = checkPasswordFormat(newPassword.value);
		showTip("tipNewPassword", msg5, msg5 == "");
		if (msg5 != "") {
			ok = false;
		}
	}
	if (!ok) {
		focusFirstError();
	}
	return ok;
}

function checkHrManagerForm() {
	return checkEmployeeForm();
}

function checkProductForm() {
	var ok = true;
	var name = document.getElementById("name");
	if (name != null && trim(name.value) == "") {
		showTip("tipName", "请输入商品名称", false);
		ok = false;
	}
	var unit = document.getElementById("unit");
	if (unit != null && trim(unit.value) == "") {
		showTip("tipUnit", "请输入单位", false);
		ok = false;
	}
	var purchasePrice = document.getElementById("purchasePrice");
	if (purchasePrice != null && !/^\d+(\.\d{1,2})?$/.test(trim(purchasePrice.value))) {
		showTip("tipPurchasePrice", "价格格式不正确", false);
		ok = false;
	}
	var salePrice = document.getElementById("salePrice");
	if (salePrice != null && !/^\d+(\.\d{1,2})?$/.test(trim(salePrice.value))) {
		showTip("tipSalePrice", "价格格式不正确", false);
		ok = false;
	}
	return ok;
}

function checkSupplierForm() {
	var name = document.getElementById("name");
	if (name != null && trim(name.value) == "") {
		showTip("tipName", "请输入供应商名称", false);
		return false;
	}
	return true;
}

function checkStoreForm() {
	var ok = true;
	var fields = [
		["name", "tipName", "门店名称"],
		["region", "tipRegion", "区域"],
		["address", "tipAddress", "地址"],
		["contact", "tipContact", "联系人"],
		["phone", "tipPhone", "联系电话"]
	];
	for (var i = 0; i < fields.length; i++) {
		if (!checkRequiredField(fields[i][0], fields[i][1], fields[i][2])) {
			ok = false;
		}
	}
	if (!ok) {
		focusFirstError();
	}
	return ok;
}

function checkQuantityForm(quantityId, tipId) {
	var el = document.getElementById(quantityId);
	if (el == null) {
		return false;
	}
	if (!/^\d+$/.test(trim(el.value)) || parseInt(el.value, 10) <= 0) {
		showTip(tipId, "数量必须是大于0的整数", false);
		return false;
	}
	showTip(tipId, "", true);
	return true;
}

function checkPurchaseForm() {
	var ok = true;
	var supplierId = document.getElementById("supplierId");
	if (supplierId != null && supplierId.value == "") {
		showTip("tipSupplierId", "请选择供应商", false);
		ok = false;
	}
	var assigneeId = document.getElementById("assigneeId");
	if (assigneeId != null && assigneeId.value == "") {
		showTip("tipAssigneeId", "请选择负责人", false);
		ok = false;
	}
	var productId = document.getElementById("productId");
	if (productId != null && productId.value == "") {
		showTip("tipProductId", "请选择商品", false);
		ok = false;
	}
	if (!checkQuantityForm("quantity", "tipQuantity")) {
		ok = false;
	}
	return ok;
}

function checkSalesForm() {
	var ok = true;
	var storeId = document.getElementById("storeId");
	if (storeId != null && storeId.value == "") {
		showTip("tipStoreId", "请选择门店", false);
		ok = false;
	}
	var assigneeId = document.getElementById("assigneeId");
	if (assigneeId != null && assigneeId.value == "") {
		showTip("tipAssigneeId", "请选择负责人", false);
		ok = false;
	}
	var productId = document.getElementById("productId");
	if (productId != null && productId.value == "") {
		showTip("tipProductId", "请选择商品", false);
		ok = false;
	}
	if (!checkQuantityForm("quantity", "tipQuantity")) {
		ok = false;
	}
	return ok;
}

function checkContactForm() {
	var ok = true;
	var phone = document.getElementById("phone");
	if (phone != null) {
		var msg = checkPhoneFormat(phone.value);
		showTip("tipPhone", msg, msg == "");
		if (msg != "") {
			ok = false;
		}
	}
	var email = document.getElementById("email");
	if (email != null) {
		var msg2 = checkEmailFormat(email.value);
		showTip("tipEmail", msg2, msg2 == "");
		if (msg2 != "") {
			ok = false;
		}
	}
	if (!ok) {
		focusFirstError();
	}
	return ok;
}


