/* ================= THÔNG BÁO ================= */
window.onload = function() {

	const success = document.getElementById("toast-success");
	const error = document.getElementById("toast-error");

	if (success && success.innerText.trim() !== "") {
		showToast(success);
	}

	if (error && error.innerText.trim() !== "") {
		showToast(error);
	}
};

function showToast(el) {
	el.classList.add("show");

	setTimeout(() => {
		el.classList.remove("show");
	}, 3000); // 3 giây tự tắt
}


document.addEventListener("DOMContentLoaded", function() {

	const menuItems = document.querySelectorAll(".menu li a");
	const title = document.querySelector(".content-header h2");
	const bodyContent = document.querySelector(".content-body");

	/* ================= LOAD MENU ĐÃ LƯU ================= */
	const lastMenu = localStorage.getItem("admin_menu");
	if (lastMenu) {
		loadContent(lastMenu);
	}

	/* ================= CLICK MENU ================= */
	menuItems.forEach(item => {
		item.addEventListener("click", function(e) {
			e.preventDefault();

			const name = this.textContent.trim();

			// 🔥 LƯU MENU ĐANG CHỌN
			localStorage.setItem("admin_menu", name);

			loadContent(name);
		});
	});

	/* ================= LOAD CONTENT ================= */
	function loadContent(name) {

		title.textContent = name;
		bodyContent.innerHTML = "";

		switch (name) {

			case "Quản lý bài viết":
				const template2 = document.getElementById("article-manager-template");
				if (template2) {
					const clone2 = template2.cloneNode(true);
					clone2.style.display = "block";
					clone2.removeAttribute("id");
					bodyContent.appendChild(clone2);
				}
				break;

			case "Quản lý danh mục":
				const template1 = document.getElementById("categoris-manager-template");
				if (template1) {
					const clone1 = template1.cloneNode(true);
					clone1.style.display = "block";
					clone1.removeAttribute("id");
					bodyContent.appendChild(clone1);
				}
				break;

			case "Quản lý tài khoản":
				const template =
					document.getElementById("user-manager-template");
				if (template) {
					const clone = template.cloneNode(true);
					clone.style.display = "block";
					clone.removeAttribute("id");
					bodyContent.appendChild(clone);
				}
				break;

			case "Thống kê lượt truy cập":
				bodyContent.innerHTML =
					"<p>Chưa có dữ liệu thống kê.</p>";
				break;

			case "Đăng xuất":
				// 🔥 XÓA MENU KHI LOGOUT
				localStorage.removeItem("admin_menu");
				window.location.href = contextPath + "/exit";
				break;

			default:
				bodyContent.innerHTML =
					"<p>Chọn chức năng để tiếp tục.</p>";
		}
	}
});

/* ================= EVENT DELEGATION (GIỮ NGUYÊN LOGIC CŨ) ================= */

document.addEventListener("click", function(e) {

	/* ===== SỬA USER ===== */
	if (e.target.classList.contains("btn-update")) {

		const modal = document.getElementById("editModal");

		// lấy dữ liệu từ button
		const id = e.target.dataset.id;
		const username = e.target.dataset.username;
		const email = e.target.dataset.email;
		const role = e.target.dataset.role;
		const avatar = e.target.dataset.avatar;
		const url = e.target.dataset.url;

		// đổ dữ liệu vào form
		document.getElementById("edit-id").value = id;
		document.getElementById("edit-username").value = username;
		document.getElementById("edit-email").value = email;
		document.getElementById("edit-role").value = role;
		document.getElementById("edit-av").value = avatar;
		document.getElementById("edit-avatar").src = url + avatar;

		modal.style.display = "flex";
	}

	/* ===== THÊM DANH MỤC ===== */
	if (e.target.classList.contains("btn-post")) {
		document.getElementById("editModal1").style.display = "flex";
	}

	/* ===== SỬA DANH MỤC ===== */
	if (e.target.classList.contains("btn-upd")) {

		const modal = document.getElementById("editModal2");

		document.getElementById("edit1-id").value = e.target.dataset.id;
		document.getElementById("edit1-name").value = e.target.dataset.name;

		modal.style.display = "flex";
	}
	/* ===== XEM BÀI VIẾT ===== */
	if (e.target.classList.contains("btn-display")) {

		const json = e.target.getAttribute("data-block");
		const blocks = JSON.parse(json);
		const url = e.target.dataset.url;
		const title = e.target.dataset.title;
		const thumbnail = e.target.dataset.thumbnail;
		document.getElementById("title").textContent = title;
		let html = "";

		blocks.sort((a, b) => a.sort_oder - b.sort_oder);

		blocks.forEach(b => {

			if (b.type === "text") {
				html += `<p>${b.value}</p>`;
			}

			if (b.type === "image") {
				html += `<img src="${url}${b.src}" style="max-width:100%;margin:10px 0">`;
			}

			if (b.type === "video") {
				html += `<video src="${url}${b.src}" controls style="width:100%"></video>`;
			}

			if (b.desc) {
				html += `<small style="color:#666">${b.desc}</small><hr>`;
			}
		});

		document.getElementById("view-body").innerHTML = html;

		// mở modal giống modal sửa danh mục
		document.getElementById("viewModal").style.display = "block";
	}


	/* ===== ĐÓNG MODAL ===== */
	if (e.target.id === "closeModal") {
		document.getElementById("editModal").style.display = "none";
		document.getElementById("editModal1").style.display = "none";
		document.getElementById("editModal2").style.display = "none";
		document.getElementById("viewModal").style.display = "none";
	}
});
