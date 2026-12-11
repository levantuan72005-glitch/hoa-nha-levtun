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

// Tin nhắn chat: tải tin mới mỗi 3 giây và gửi trả lời không cần tải lại trang.
(function () {
    "use strict";

    var box = document.getElementById("adminChatMessages");
    var form = document.getElementById("adminChatForm");
    if (!box || !form) return;
    var input = document.getElementById("adminChatInput");
    var ctx = box.getAttribute("data-ctx") || "";
    var customerId = box.getAttribute("data-customer-id") || "";
    var lastId = 0;
    box.querySelectorAll(".admin-chat-row[data-id]").forEach(function (row) {
        var id = parseInt(row.getAttribute("data-id"), 10) || 0;
        if (id > lastId) lastId = id;
    });
    var loading = false;

    function scrollBottom() { box.scrollTop = box.scrollHeight; }
    function render(messages) {
        (messages || []).forEach(function (m) {
            if (m.id <= lastId) return;
            lastId = m.id;
            var row = document.createElement("div");
            row.className = "admin-chat-row " + (m.mine ? "mine" : "theirs");
            row.setAttribute("data-id", String(m.id));
            var bubble = document.createElement("div");
            bubble.className = "admin-chat-bubble";
            var text = document.createElement("span");
            text.textContent = m.message; /* textContent: không chèn HTML lạ */
            var time = document.createElement("span");
            time.className = "admin-chat-time";
            time.textContent = m.time || "";
            bubble.appendChild(text);
            bubble.appendChild(time);
            row.appendChild(bubble);
            box.appendChild(row);
        });
        scrollBottom();
    }
    function load() {
        if (loading) return;
        loading = true;
        fetch(ctx + "/admin/chat/messages?customerId=" + encodeURIComponent(customerId)
                + "&after=" + lastId, { headers: { "Accept": "application/json" } })
            .then(function (r) { return r.json(); })
            .then(function (data) { if (data && data.ok) render(data.messages); })
            .catch(function () { /* lần poll sau thử lại */ })
            .then(function () { loading = false; });
    }
    form.addEventListener("submit", function (event) {
        event.preventDefault();
        var message = input.value.trim();
        if (!message) return;
        input.value = "";
        var body = new URLSearchParams();
        body.set("customerId", customerId);
        body.set("message", message);
        body.set("after", String(lastId));
        fetch(ctx + "/admin/chat/messages", { method: "POST", body: body })
            .then(function (r) { return r.json(); })
            .then(function (data) {
                if (data && data.ok) render(data.messages);
                else input.value = message;
            })
            .catch(function () { input.value = message; });
    });
    scrollBottom();
    window.setInterval(load, 3000);
})();
