// Giao diện quản trị Hoa nhà LevTun: thu gọn sidebar, xác nhận xóa, thêm/xóa dòng biến thể.
(function () {
    "use strict";

    var toggle = document.getElementById("adminSidebarToggle");
    if (toggle) {
        toggle.addEventListener("click", function () {
            document.body.classList.toggle("sidebar-collapsed");
        });
    }

    document.querySelectorAll("form.js-confirm").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            var message = form.getAttribute("data-confirm") || "Bạn chắc chắn muốn thực hiện?";
            if (!window.confirm(message)) {
                event.preventDefault();
            }
        });
    });

    var addVariantBtn = document.getElementById("addVariantRow");
    var variantBody = document.getElementById("variantRows");
    var variantTemplate = document.getElementById("variantRowTemplate");
    if (addVariantBtn && variantBody && variantTemplate) {
        addVariantBtn.addEventListener("click", function () {
            var row = variantTemplate.content.firstElementChild.cloneNode(true);
            variantBody.appendChild(row);
            var firstInput = row.querySelector("input");
            if (firstInput) firstInput.focus();
        });
    }

    if (variantBody) {
        variantBody.addEventListener("click", function (event) {
            var btn = event.target.closest(".js-remove-variant");
            if (!btn) return;
            var row = btn.closest("tr");
            if (row) row.remove();
        });
    }
})();
